# 01 · HTTP File Server

> Serve a folder over HTTP using the JDK's own web server.

**Beginner** · about 45 minutes

A real static web server built on the JDK's built-in com.sun.net.httpserver — no frameworks, no dependencies. Point it at a folder and it serves the files over HTTP, with directory listings, correct content types, a health endpoint and a path-traversal guard. Run it and open the URL in a browser.

### The mistake this avoids: Serving every file on the disk

A file server resolves whatever path the browser asks for against a root folder. Ask for /../../etc/passwd and a naive server hands it over. The three lines that resolve, normalise and then check startsWith(root) are the whole difference between a demo and something you can leave running.

## What you'll learn

- com.sun.net.httpserver
- HTTP request handling
- content-type mapping
- path-traversal safety

## What it does

- Serves any directory over HTTP
- Directory listings and index.html
- Correct MIME types
- A /health endpoint
- Blocks ../ path traversal

## How it works

1. HttpServer.create binds a port; a handler answers every request.
2. The handler resolves the URL path to a file inside the served root.
3. It refuses paths that escape the root, then streams the file with a MIME type.
4. Run with no args for a self-test that starts the server and requests itself.

## Files in this project

- `StaticServer.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/01-http-file-server
javac *.java
java StaticServer selftest
```

The `selftest` run starts the server, sends it a request, prints the result and exits — proof it works without leaving anything running.

**Using it for real.** Pass your own arguments:

```bash
java StaticServer 8080 .
```

The server then runs continuously until you stop it with `Ctrl+C` — connect to it from your browser, with `curl`, or from the companion client, depending on the project.

## What to expect

The self-test spins the server up on a free port, makes real requests to it, prints the responses (status codes and bodies) and shuts down cleanly. In real use the server keeps running until you stop it.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why normalise the path before checking it, instead of just rejecting any path containing '..'?
2. The server calls Files.readAllBytes before sending a response. What happens when someone downloads a 4 GB file?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Take the port from the command line instead of hard-coding it, and print the URL to open.**

> Hint: main() already builds the server; read args[0] when it is present and fall back to the current default.

**2. A file named `<img src=x onerror=alert(1)>.txt` currently injects HTML into the directory listing. Escape the names.**

> Hint: listing() appends file names straight into a StringBuilder of HTML.

**3. Stream the response body instead of reading the whole file into memory.**

> Hint: HttpExchange gives you an OutputStream; Files.newInputStream gives you the file.

**4. Support the Range header so a download can be resumed.**

> Hint: A browser sends `Range: bytes=1000-`; the reply is status 206 with a Content-Range header.

## Answers

**Check 1.** Why normalise the path before checking it, instead of just rejecting any path containing '..'?

Because '..' can be hidden. A path like /files/a/../../etc only reveals where it really points once the segments are collapsed. normalize() does the collapsing, and then startsWith() asks the only question that matters: is the result still inside the root folder?

**Check 2.** The server calls Files.readAllBytes before sending a response. What happens when someone downloads a 4 GB file?

The entire file is loaded into the heap before a single byte reaches the client, so two or three large downloads at once will exhaust memory. Copying from an InputStream into the response body keeps memory flat no matter how big the file is.

**Exercise 1.** Take the port from the command line instead of hard-coding it, and print the URL to open.

Parse args[0] with Integer.parseInt inside a try, print a clear message and exit with a non-zero code if it is not a number, then pass it to start().

**Exercise 2.** A file named `<img src=x onerror=alert(1)>.txt` currently injects HTML into the directory listing. Escape the names.

Replace &, < and > with their entities before appending, exactly as the Markdown converter in project 09 does. Escape first, then build the markup - never the other way round.

**Exercise 3.** Stream the response body instead of reading the whole file into memory.

Send the headers with the file's size from Files.size(), then copy the input stream into the response body with transferTo(). Memory use stops depending on file size.

**Exercise 4.** Support the Range header so a download can be resumed.

Parse the start and end offsets, seek with a SeekableByteChannel or skip() on the stream, reply 206 and send only that slice. Reply 416 when the range falls outside the file.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Servers & Networking.
