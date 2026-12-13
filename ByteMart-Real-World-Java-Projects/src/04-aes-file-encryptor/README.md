# 04 · AES File Encryptor

> Password-protect any file with authenticated AES-256, streamed a chunk at a time.

**Intermediate** · about 60 minutes

A working command-line encryption tool. A password is stretched into a 256-bit key with PBKDF2 and a random salt, and the file is encrypted with AES in GCM mode, which detects tampering as well as hiding the contents. Files are streamed through the cipher in chunks, so a file bigger than the computer's memory encrypts just as happily as a small one, and the password can be typed privately instead of being left in your shell history.

### The mistake this avoids: Letting a wrong password fail silently

The obvious way to stream through a cipher is CipherInputStream. It also swallows the exception GCM raises when the authentication tag does not match, so a wrong password produces a truncated file and no error at all - the one outcome authenticated encryption exists to prevent. Calling doFinal() by hand keeps the failure visible.

## What you'll learn

- AES-GCM authenticated encryption
- PBKDF2 key derivation with a salt
- streaming through a Cipher
- command-line design and exit codes

## What it does

- encrypt and decrypt any file, of any size, from the command line
- password asked for privately when it is not passed as an option
- a wrong password is detected and reported, not silently ignored
- half-written output is deleted if anything goes wrong
- --help, proper error messages and script-friendly exit codes

## How it works

1. The password plus a random salt go through PBKDF2 to become a 256-bit key.
2. The salt and nonce are written at the front of the file; neither is secret.
3. The file is pushed through the cipher in 64 KB chunks rather than loaded into memory.
4. doFinal() is called by hand so a failed authentication tag is reported as an error.

## Files in this project

- `FileEncryptor.java` — the encryption engine and the command-line interface around it
- `Cli.java` — the small shared argument parser: flags, options and positional arguments
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/04-aes-file-encryptor
javac *.java
java FileEncryptor
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java FileEncryptor encrypt in.txt out.enc
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The salt and the nonce are written to the front of the file in plain sight. Why is that safe?
2. Why stretch the password through 65,536 rounds of PBKDF2 instead of hashing it once?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Print progress while encrypting a large file.**

> Hint: pump() already sees every chunk, and Files.size() gives you the total.

**2. Add a header byte recording the format version.**

> Hint: Write it before the salt, and read it before deriving the key.

**3. Encrypt every file under a folder, keeping the structure.**

> Hint: Files.walk gives you the files; project 21 shows how to mirror a tree.

**4. Store the iteration count in the header so it can be raised later.**

> Hint: Hardware gets faster, so today's cost is tomorrow's convenience for an attacker.

## Answers

**Check 1.** The salt and the nonce are written to the front of the file in plain sight. Why is that safe?

Neither is a secret. They exist so that the same password produces a different key and a different ciphertext every time, which stops an attacker recognising repeated content or reusing precomputed tables. Hiding them would only mean you could never decrypt. The password is the secret.

**Check 2.** Why stretch the password through 65,536 rounds of PBKDF2 instead of hashing it once?

To make guessing expensive. A single SHA-256 lets an attacker test billions of candidate passwords per second; tens of thousands of rounds cut that by orders of magnitude. The honest user pays the cost once, for a fraction of a second.

**Exercise 1.** Print progress while encrypting a large file.

Count the bytes read and print a percentage to stderr, not stdout, so the output can still be redirected. Only print when the number actually changes, or the terminal becomes the bottleneck.

**Exercise 2.** Add a header byte recording the format version.

Write a single byte (say 1) at the front, and refuse to decrypt a file whose version you do not recognise, with a clear message. This is what lets you change the format later without corrupting old files.

**Exercise 3.** Encrypt every file under a folder, keeping the structure.

Walk the source, derive each output path by relativising against the root, create parent folders, and encrypt file by file. Decide what happens when one file fails halfway through - stopping and saying so beats a half-done job.

**Exercise 4.** Store the iteration count in the header so it can be raised later.

Write the count as four bytes after the version, read it back on decryption, and reject anything below a sensible floor. Now old files still open while new ones are stronger.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Security & Files.
