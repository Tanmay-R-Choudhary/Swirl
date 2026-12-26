# Swirl

My Java solutions to the [Fly.io distributed systems challenges](https://fly.io/dist-sys), run against [Maelstrom](https://github.com/jepsen-io/maelstrom), the Jepsen-based workbench for testing distributed systems.

Each node is a plain process that reads JSON messages from `stdin` and writes replies to `stdout`. Maelstrom spins up the nodes, simulates the network, injects faults, and checks the results.

> Work in progress. I'm building this challenge by challenge and keeping the repo public as I go.

## Progress

- [x] Init handshake
- [x] 1. Echo
- [x] 2. Unique ID Generation
- [x] 3. Broadcast (a–e)
- [x] 4. Grow-Only Counter
- [ ] 5. Kafka-Style Log (a–c): single-node (5a) done, multi-node (5b–5c) pending
- [ ] 6. Totally-Available Transactions (a–c)

## How it works

```
Maelstrom ──JSON line──▶ stdin ─▶ SwirlMessageHandler ─▶ SwirlExecutor (thread pool)
                                                              │
                                                    SwirlMessageType ─▶ SwirlHandler
                                                              │
Maelstrom ◀──JSON line(s)── stdout ◀──── replies ◀────────────────┘

SwirlGossipMechanism (timer, every 100ms) ──gossip──▶ stdout ─▶ neighbours
                                          ◀─gossip_ok── (retry until acked)
```

- **Message loop**: `SwirlMessageHandler` reads one JSON message per line and writes replies back. Logs go to `stderr` so `stdout` stays a clean protocol channel.
- **Dispatch**: each `SwirlMessageType` (`init`, `echo`, `generate`, ...) is bound to a `SwirlHandler`. A new workload means a new type and a new handler.
- **Handlers**: a handler takes the incoming message and returns a list of messages to send, so it can reply with zero, one or many. Replies are built from a copy of the request, so the original is never mutated.
- **Concurrency**: messages are handled on a thread pool, so a slow handler doesn't block reading the next message.
- **Typed message bodies**: `SwirlMessageBody` has a field for every protocol field (`key`, `offsets`, `delta`, ...). Null fields are left out of the JSON, so one class serves every workload. A custom serializer writes poll results as `[offset, msg]` pairs.
- **Unique IDs**: `generate` replies with a [ULID](https://github.com/f4b6a3/ulid-creator). IDs are time-ordered and effectively collision-free, so nodes never need to coordinate, which keeps them available during network partitions.
- **Broadcast**: `broadcast` stores a value and acks, `read` returns what the node has seen, and `topology` records the node's neighbours.
- **Grow-only counter**: each `add` is stored as an event with a unique ID and a delta, rather than a running total. Nodes merge event sets by union and `read` sums them, so a duplicate delivery never double counts.
- **Gossip**: every 100ms a node sends its new events to up to 2 random neighbours (when no topology is given, every other node is a neighbour) and keeps re-sending until each target replies with `gossip_ok`. Receivers ignore events they already hold, so retries are harmless. Once acked, the batch is considered fully gossiped and the next batch starts. Errors inside the timer are logged instead of silently stopping gossip.
- **Kafka-style log**: each key has an append-only, in-memory log (`LogStore`). `send` appends a message and returns its offset, `poll` returns `[offset, msg]` pairs from the requested offsets, `commit_offsets` records the committed offset per key, and `list_committed_offsets` reads them back. Logs live on the node that received them and are not replicated yet, so this covers the single-node challenge.
- **Node state**: `SwirlStore` holds the node ID, cluster membership and neighbours, plus events in three thread-safe stages: *incoming* (new, not yet gossiped), *gossiping* (the batch in flight) and *messages* (fully gossiped).

## Running it

Requirements: JDK 17+, Maven, and a [Maelstrom](https://github.com/jepsen-io/maelstrom/releases) release (needs Graphviz and gnuplot for its reports).

```bash
./build.sh          # mvn clean install, produces target/swirl-1.0-SNAPSHOT.jar
```

Point `run.sh` at your built jar, then run a workload:

```bash
./maelstrom test -w echo --bin /path/to/swirl/run.sh --node-count 1 --time-limit 10
```

Broadcast across five nodes:

```bash
./maelstrom test -w broadcast --bin /path/to/swirl/run.sh --node-count 5 --time-limit 20 --rate 10
```

Single-node Kafka-style log:

```bash
./maelstrom test -w kafka --bin /path/to/swirl/run.sh --node-count 1 --concurrency 2n --time-limit 20 --rate 1000
```

Grow-only counter with partitions:

```bash
./maelstrom test -w g-counter --bin /path/to/swirl/run.sh --node-count 3 --rate 100 --time-limit 20 --nemesis partition
```

The unique ID workload with partitions:

```bash
./maelstrom test -w unique-ids --bin /path/to/swirl/run.sh --time-limit 30 --rate 1000 --node-count 3 --availability total --nemesis partition
```

A passing run ends with `Everything looks good! ヽ('ー`)ノ`. If a node misbehaves, its stderr is in `store/latest/node-logs/`.

## Layout

```
src/main/java/com/example/swirl/
├── App.java            entry point
├── message/            message model, type enum, stdin/stdout loop
├── handler/            one handler per message type
├── executor/           thread pool that runs handlers
├── gossip/             periodic gossip to neighbours
├── log/                per-key append-only logs
├── serializer/         custom JSON serializers
├── utils/              handler lookup helpers
└── store/              shared node state
```

## License

See [LICENSE](LICENSE).
