# 02 · REST Task API

> A JSON REST API with in-memory CRUD — zero dependencies.

**Intermediate** · about 60 minutes · worth doing first: project 01

A working REST API for a task list, built on the JDK web server with hand-rolled JSON. It supports listing, creating, fetching and deleting tasks over real HTTP verbs, returning JSON with the right status codes. This is the shape of a backend service, stripped to its essence so you can see every moving part.

### The mistake this avoids: A plain HashMap behind a web server

Every request runs on its own thread, so the task store is written to concurrently. A plain HashMap resized by two threads at once can corrupt its own table - the classic symptom is a reader spinning forever on a broken chain. ConcurrentHashMap makes each put atomic, and the AtomicInteger does the same for id generation.

## What you'll learn

- REST verbs
- JSON request/response
- in-memory store
- status codes

## What it does

- GET /tasks lists all
- POST /tasks creates one
- GET /tasks/{id} fetches one
- DELETE /tasks/{id} removes one
- Thread-safe store

## How it works

1. One handler routes on the HTTP method and the path.
2. POST reads a JSON body, pulls out the title, and stores a new task.
3. Responses are built as JSON strings with the correct status code.
4. The self-test posts a task then lists tasks to prove the round-trip.

## Files in this project

- `TaskApi.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/02-rest-task-api
javac *.java
java TaskApi selftest
```

The `selftest` run starts the server, sends it a request, prints the result and exits — proof it works without leaving anything running.

**Using it for real.** Pass your own arguments:

```bash
java TaskApi 8080
```

The server then runs continuously until you stop it with `Ctrl+C` — connect to it from your browser, with `curl`, or from the companion client, depending on the project.

## What to expect

The self-test spins the server up on a free port, makes real requests to it, prints the responses (status codes and bodies) and shuts down cleanly. In real use the server keeps running until you stop it.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Ids come from an AtomicInteger. What breaks if you use store.size() + 1 instead?
2. The JSON is written by hand. When does that stop being a reasonable choice?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. GET /tasks/abc currently fails with a 500. Make it a 400 with a JSON message.**

> Hint: route() calls Integer.valueOf(parts[2]) before it knows the value is a number.

**2. Support GET /tasks?done=true to return only finished or only unfinished tasks.**

> Hint: ex.getRequestURI().getQuery() gives you the raw query string.

**3. Make the tasks survive a restart by saving them to a file on every change.**

> Hint: Project 07 writes and reads a CSV; the same idea works here.

**4. Require an Authorization header and reject anything without it.**

> Hint: ex.getRequestHeaders().getFirst("Authorization") returns null when absent.

## Answers

**Check 1.** Ids come from an AtomicInteger. What breaks if you use store.size() + 1 instead?

Two threads can read the same size and both create id 4, so one task silently overwrites the other. Deleting a task is worse: size() goes down and the next id collides with a task that still exists. A counter that only ever moves forward avoids both.

**Check 2.** The JSON is written by hand. When does that stop being a reasonable choice?

As soon as the data contains anything you did not anticipate - a quote, a newline, a non-Latin character, a nested object. The escaping rules are small but easy to get subtly wrong, and a wrong escape is a broken response, not a compile error.

**Exercise 1.** GET /tasks/abc currently fails with a 500. Make it a 400 with a JSON message.

Wrap the parse, and on NumberFormatException reply 400 with {"error":"id must be a number"}. A 500 means the server broke; a 400 means the caller did - the difference matters to whoever is debugging.

**Exercise 2.** Support GET /tasks?done=true to return only finished or only unfinished tasks.

Parse the query into a small map, and filter the values of the store before building the JSON. Decide what an unknown value like ?done=maybe should do, and make it a 400 rather than silently ignoring it.

**Exercise 3.** Make the tasks survive a restart by saving them to a file on every change.

Write the store to a file after each mutation and read it back in the constructor. Then notice the cost: every request now does file IO. That tension is exactly why projects 13-18 use a database instead.

**Exercise 4.** Require an Authorization header and reject anything without it.

Compare against a token read from an environment variable, reply 401 when it is missing or wrong, and make sure the check runs before any parsing. Never hard-code the token in the source.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Servers & Networking.
