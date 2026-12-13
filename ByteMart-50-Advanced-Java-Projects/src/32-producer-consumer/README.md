# 32 · Producer-Consumer

The classic coordination problem, solved cleanly.

The producer-consumer problem, solved with a BlockingQueue that handles all the waiting and signalling for you. It is the canonical concurrency exercise, and using a BlockingQueue shows the modern lesson: reach for the right concurrent structure before you reach for wait and notify.

## Run

```bash
cd src/32-producer-consumer
javac ProducerConsumer.java && java ProducerConsumer
```
