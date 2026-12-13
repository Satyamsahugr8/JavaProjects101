# 05 · Password Vault

> An encrypted secrets store, unlocked by one master password.

**Intermediate** · about 50 minutes · worth doing first: project 04

A password manager that keeps your secrets in a single AES-GCM encrypted file, unlocked by a master password. Add entries, save the encrypted vault, and reload it later — and if the master password is wrong, decryption simply fails. It shows how a real vault ties together key derivation, encryption and serialisation into one trustworthy tool.

### The mistake this avoids: Trusting that a wrong master password will announce itself

The vault is encrypted with AES-GCM, so opening it with the wrong password fails with an authentication error rather than returning plausible-looking rubbish. That is the property to check for in any format that claims to be encrypted: being unreadable is not the same as being tamper-evident.

## What you'll learn

- master-password encryption
- serialising a store
- AES-GCM
- PBKDF2

## What it does

- Store name/secret entries
- Encrypts the whole vault at rest
- Unlocks with a master password
- Wrong master password fails cleanly

## How it works

1. Hold the entries in a map, then serialise them to a single blob.
2. Encrypt that blob with a key derived from the master password.
3. Saving writes only ciphertext to disk — the secrets never touch it in the clear.
4. Loading decrypts and re-parses; a wrong password fails the GCM check.

## Files in this project

- `PasswordVault.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/05-password-vault
javac *.java
java PasswordVault
```

That runs a self-contained demo with sample data.

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The crypto methods take char[] for the password rather than String. Why?
2. Two people choose the same master password. Are their vault files identical?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Replace the scripted demo in main() with a real command line: add, get and list.**

> Hint: Projects 04 and 06 use a small shared Cli class; the same shape fits here.

**2. Add a password generator: a --generate flag that stores a strong random secret.**

> Hint: SecureRandom, not Random - and pick from a defined alphabet.

**3. Record when each entry was last changed, and show it in the listing.**

> Hint: The stored value becomes a small record rather than a bare string.

**4. Support changing the master password without exposing the secrets to disk.**

> Hint: Load with the old password, save with the new one - the danger is what happens in between.

## Answers

**Check 1.** The crypto methods take char[] for the password rather than String. Why?

A String cannot be erased. It stays on the heap until the collector happens to reclaim it, and it can be duplicated by interning or captured in a heap dump. A char[] can be overwritten with zeros the moment you are done with it.

**Check 2.** Two people choose the same master password. Are their vault files identical?

No. The salt is random, so the derived keys differ, and the nonce is random, so the ciphertexts differ too. If the files were identical, anyone holding both could tell that the two passwords match - which is already a leak.

**Exercise 1.** Replace the scripted demo in main() with a real command line: add, get and list.

Take the vault file as an argument, ask for the master password without echoing it, and dispatch on the first positional argument. Print secrets only when explicitly asked for, never in a listing.

**Exercise 2.** Add a password generator: a --generate flag that stores a strong random secret.

Build the string by indexing an alphabet with SecureRandom, make the length an option, and print the generated value once so the user can paste it somewhere. Rejecting ambiguous characters like l and 1 is a thoughtful touch.

**Exercise 3.** Record when each entry was last changed, and show it in the listing.

Store the secret with an Instant, update it in put(), and print the age in the listing. Then the vault can answer the question that actually matters: which of these passwords is ancient?

**Exercise 4.** Support changing the master password without exposing the secrets to disk.

Decrypt into memory, write the re-encrypted vault to a temporary file, and only then move it over the original. If the process dies midway the old vault is still intact, which is the whole point of writing to a temp file.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Security & Files.
