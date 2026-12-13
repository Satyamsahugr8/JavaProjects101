# 19 · GitHub API Client

> Call a real REST API and parse its JSON — no libraries.

**Intermediate** · about 60 minutes · worth doing first: project 02

A client that calls the live GitHub REST API over HTTPS, then parses the JSON response with a small parser written from scratch. It prints a user's profile and their top repositories by stars. Consuming a real API and turning its JSON into objects is the single most common thing a Java backend does — here it is with nothing but the JDK.

### The mistake this avoids: Pulling in a library to read four fields

The JSON here is parsed by a small recursive descent parser written by hand - value calls object, object calls value, and the structure of the code mirrors the structure of the format. It is about eighty lines, it has no dependencies, and writing one is the fastest way to stop finding parsers mysterious.

## What you'll learn

- HttpClient over HTTPS
- request headers
- JSON parsing from scratch
- modelling API responses

## What it does

- Calls the live GitHub API
- Hand-written JSON parser
- Profile and repo listing
- Top repos ranked by stars

## How it works

1. Send an HTTPS GET with a User-Agent header using HttpClient.
2. Parse the JSON body with a small recursive parser into maps and lists.
3. Read the fields you need out of the parsed structure.
4. Fetch the repos array, rank by stars, and print the top few.

## Files in this project

- `GitHubApiClient.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/19-github-api-client
javac *.java
java GitHubApiClient octocat
```

This runs the built-in demo end to end with no setup.

**Using it for real.** Pass your own arguments:

```bash
java GitHubApiClient torvalds
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The parser has a method for each kind of value, and they call each other. What is that technique called, and why does it suit JSON?
2. What should this client do when GitHub replies 403 because the rate limit is exhausted?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Report the rate limit remaining after each call.**

> Hint: The response headers carry x-ratelimit-remaining and x-ratelimit-reset.

**2. List a user's repositories, sorted by stars.**

> Hint: A second endpoint, and the parser already handles arrays.

**3. Handle pagination, so more than thirty repositories come back.**

> Hint: GitHub sends a Link header with rel="next".

**4. Add a token from an environment variable to raise the rate limit.**

> Hint: An Authorization header, read from the environment - never from the source.

## Answers

**Check 1.** The parser has a method for each kind of value, and they call each other. What is that technique called, and why does it suit JSON?

Recursive descent. JSON is defined recursively - an array holds values, and a value may be an array - so a parser whose call graph has the same shape as the grammar needs almost no bookkeeping. The call stack does the remembering for you.

**Check 2.** What should this client do when GitHub replies 403 because the rate limit is exhausted?

Say so plainly, and ideally say when the limit resets - the answer is in the response headers. Treating it as a generic failure sends the user hunting for a bug in their own code when the fix is to wait or authenticate.

**Exercise 1.** Report the rate limit remaining after each call.

Read them from the HttpResponse headers and print them, converting the reset epoch seconds into a readable time. Now the tool explains itself when it stops working.

**Exercise 2.** List a user's repositories, sorted by stars.

Fetch the repos endpoint, map each object to a small record, and sort. Watch for a user with no repositories - an empty array is valid JSON and should not look like an error.

**Exercise 3.** Handle pagination, so more than thirty repositories come back.

Follow the next link until it is absent, accumulating results. Cap the number of pages so a mistake cannot turn into hundreds of requests.

**Exercise 4.** Add a token from an environment variable to raise the rate limit.

Send the header only when the variable is set, so the tool still works without one. Make certain the token is never printed, including in any debug output you add while working on this.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — APIs, Media & Dev Tools.
