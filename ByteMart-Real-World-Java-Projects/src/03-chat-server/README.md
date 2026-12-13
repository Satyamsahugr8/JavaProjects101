# 03 · Multi-threaded Chat

> A TCP chat server that broadcasts to every connected client.

**Intermediate** · about 50 minutes · worth doing first: project 01

A multi-threaded chat server over raw TCP sockets, with a matching client. The server accepts many connections at once — each on its own thread — and broadcasts every message to everyone. It is the clearest possible introduction to socket programming and the thread-per-connection model that classic servers use.

### The mistake this avoids: Iterating a list while another thread adds to it

Broadcasting walks the list of connected clients while new clients are still arriving on the accept thread. With a plain ArrayList that throws ConcurrentModificationException at the worst possible moment - under load. The collection here is chosen so that reading is safe while writing happens.

## What you'll learn

- TCP sockets
- thread-per-connection
- broadcasting
- concurrent client set

## What it does

- Accepts many clients at once
- Broadcasts every message
- Announces joins
- A companion client included

## How it works

1. A ServerSocket accepts connections in a loop.
2. Each accepted client gets its own thread that reads its messages.
3. Every message is broadcast to all connected clients' output streams.
4. The self-test starts the server and connects two clients to prove delivery.

## Files in this project

- `ChatServer.java` — entry point — the class you run (`main` lives here)
- `ChatClient.java` — companion client — run it in a second terminal once the server is up
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/03-chat-server
javac *.java
java ChatServer selftest
```

The `selftest` run starts the server, sends it a request, prints the result and exits — proof it works without leaving anything running.

**Using it for real.** Pass your own arguments:

```bash
java ChatServer 9000   # then: java ChatClient localhost 9000
```

The server then runs continuously until you stop it with `Ctrl+C` — connect to it from your browser, with `curl`, or from the companion client, depending on the project.

## What to expect

The self-test spins the server up on a free port, makes real requests to it, prints the responses (status codes and bodies) and shuts down cleanly. In real use the server keeps running until you stop it.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Every client gets its own thread. Where does that design stop working?
2. Why does the server keep a PrintWriter per client rather than writing to the socket when it needs to?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Let each client pick a nickname, and prefix every broadcast with it.**

> Hint: Treat the first line a client sends as its name, before the message loop starts.

**2. Add /who to list who is connected and /quit to leave cleanly.**

> Hint: Check whether the line starts with '/' before treating it as a message.

**3. Replay the last 20 messages to anyone who joins.**

> Hint: A fixed-size queue of strings, appended on every broadcast.

**4. Add rooms, so a message only reaches people in the same room.**

> Hint: A map from room name to the set of clients in it.

## Answers

**Check 1.** Every client gets its own thread. Where does that design stop working?

Each thread reserves around a megabyte of stack, and nearly all of them sit blocked waiting for input. A few thousand idle clients can exhaust memory while the CPU does nothing. That is the problem non-blocking IO, and more recently virtual threads, exist to solve.

**Check 2.** Why does the server keep a PrintWriter per client rather than writing to the socket when it needs to?

The writer wraps the socket's stream once, with buffering and character encoding already set up. Creating a new one per message would risk mixing encodings and losing buffered output when it is garbage collected.

**Exercise 1.** Let each client pick a nickname, and prefix every broadcast with it.

Read one line in handle() before entering the loop, store it alongside the writer, and broadcast 'name: message'. Decide what to do about an empty or duplicate name - rejecting it is a fine answer, as long as you say so.

**Exercise 2.** Add /who to list who is connected and /quit to leave cleanly.

Handle commands in the read loop: /who replies to that client only, /quit closes the socket and removes them from the list. Anything else starting with / should get an 'unknown command' reply rather than being broadcast.

**Exercise 3.** Replay the last 20 messages to anyone who joins.

Keep an ArrayDeque bounded to 20: add on broadcast, drop from the head when it is full, and write the contents to a new client after they choose a name. Guard the deque, because several threads reach it.

**Exercise 4.** Add rooms, so a message only reaches people in the same room.

Give each client a current room, default it to something like 'lobby', add /join to move them, and make broadcast take the room. The interesting part is removing empty rooms without racing a client who is joining one.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Servers & Networking.
