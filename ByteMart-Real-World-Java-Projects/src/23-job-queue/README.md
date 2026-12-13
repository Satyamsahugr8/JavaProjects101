# 23 · Concurrent Job Queue

> A worker-pool job runner with retries and graceful shutdown.

**Advanced** · about 70 minutes · worth doing first: project 03

A concurrent job queue: several worker threads pull tasks from a shared blocking queue, run them, retry the ones that fail transiently, and shut down cleanly once everything is done. This is the producer-consumer pattern that sits underneath real task systems — thread-safe counters, retries and a graceful stop, all with the JDK's concurrency toolkit.

### The mistake this avoids: Sharing a plain field between threads

The flag that tells the workers to stop is volatile, because without it a worker may keep reading a stale copy from its own cache and never notice the shutdown. The queue is a BlockingQueue for the same class of reason: handing work between threads safely is not something to improvise with wait and notify.

## What you'll learn

- producer-consumer
- BlockingQueue
- worker pool
- retries & graceful shutdown

## What it does

- Fixed pool of worker threads
- Thread-safe job queue
- Automatic retry on failure
- Clean shutdown when drained

## How it works

1. Workers block on a shared queue, taking jobs as they arrive.
2. A job that throws is requeued until it succeeds or hits the retry limit.
3. Atomic counters track completed, retried and failed jobs safely.
4. A latch signals when every job is done, then the pool stops cleanly.

## Files in this project

- `JobQueue.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/23-job-queue
javac *.java
java JobQueue
```

That runs a self-contained demo with sample data.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why does taking work from a BlockingQueue beat a loop that checks whether the queue is empty?
2. The stop flag is volatile. What actually goes wrong without that keyword?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Retry a failed job up to three times before giving up.**

> Hint: Count the attempts on the job, and put it back on the queue.

**2. Add a dead letter list for jobs that fail every attempt.**

> Hint: Somewhere for the failures to go, so they are not just logged and lost.

**3. Give jobs priorities, so urgent work overtakes the rest.**

> Hint: PriorityBlockingQueue needs the jobs to be comparable.

**4. Report throughput: jobs finished per second, updated as it runs.**

> Hint: The counters are already atomic.

## Answers

**Check 1.** Why does taking work from a BlockingQueue beat a loop that checks whether the queue is empty?

A polling loop burns a core doing nothing while it waits. take() parks the thread until work arrives and the operating system wakes it, so idle workers cost nothing. It also makes the handover atomic, so two workers never take the same job.

**Check 2.** The stop flag is volatile. What actually goes wrong without that keyword?

Each thread may cache the field in a register or a local cache line, so a worker can keep seeing the old value after another thread has changed it - and loop forever. volatile forces the read to go to main memory every time.

**Exercise 1.** Retry a failed job up to three times before giving up.

Increment an attempt counter and requeue while it is under the limit, recording the last error. Adding a short delay between attempts is what keeps a permanently broken job from spinning the pool.

**Exercise 2.** Add a dead letter list for jobs that fail every attempt.

Collect them with the exception that finished them off and print the list in the summary. A queue that silently drops work is worse than one that stops.

**Exercise 3.** Give jobs priorities, so urgent work overtakes the rest.

Order by priority and then by submission time, so equal priorities stay fair. Then think about starvation - a stream of urgent jobs can mean the low priority ones never run at all.

**Exercise 4.** Report throughput: jobs finished per second, updated as it runs.

Sample the completed count on a timer and print the rate. Watch what happens to the number as you change the number of workers - and notice where adding more stops helping, which is the point of the whole exercise.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — APIs, Media & Dev Tools.
