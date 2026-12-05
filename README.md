# Swirl

My Java solutions to the [Fly.io distributed systems challenges](https://fly.io/dist-sys), run against [Maelstrom](https://github.com/jepsen-io/maelstrom), the Jepsen-based workbench for testing distributed systems.

Each node is a plain process that reads JSON messages from `stdin` and writes replies to `stdout`. Maelstrom spins up the nodes, simulates the network, injects faults, and checks the results.

> Work in progress. I'm building this challenge by challenge and keeping the repo public as I go.

## Progress

- [x] Init handshake
- [x] 1. Echo
- [x] 2. Unique ID Generation
- [x] 3. Broadcast (a–e)
- [ ] 4. Grow-Only Counter
- [ ] 5. Kafka-Style Log (a–c)
- [ ] 6. Totally-Available Transactions (a–c)

## How it works

```
Maelstrom ──JSON line──▶ stdin ─▶ SwirlMessageHandler ─▶ SwirlExecutor (thread pool)
                                                              │
                                                    SwirlMessageType ─▶ SwirlHandler
                                                              │
Maelstrom ◀──JSON line(s)── stdout ◀──── replies ◀────────────────┘

SwirlGossipMechanism (timer, every 100ms) ──gossip──▶ stdout ─▶ neighbours
```

- **Message loop**: `SwirlMessageHandler` reads one JSON message per line and writes replies back. Logs go to `stderr` so `stdout` stays a clean protocol channel.
- **Dispatch**: each `SwirlMessageType` (`init`, `echo`, `generate`, ...) is bound to a `SwirlHandler`. A new workload means a new type and a new handler.
- **Handlers**: a handler takes the incoming message and returns a list of messages to send, so it can reply with zero, one or many. Replies are built from a copy of the request, so the original is never mutated.
- **Concurrency**: messages are handled on a thread pool, so a slow handler doesn't block reading the next message.
- **Flexible message bodies**: only `type`, `msg_id` and `in_reply_to` are typed fields. Everything else is kept in a map via `@JsonAnySetter`, so each workload can add its own fields without touching the base model.
- **Unique IDs**: `generate` replies with a [ULID](https://github.com/f4b6a3/ulid-creator). IDs are time-ordered and effectively collision-free, so nodes never need to coordinate, which keeps them available during network partitions.
- **Broadcast**: each node keeps a thread-safe set of the values it has seen. `broadcast` stores a value and acks, `read` returns everything seen so far, and `topology` records the node's neighbours.
- **Gossip**: a background timer (`SwirlGossipMechanism`) sends up to 10 random known values to up to 2 random neighbours every 100ms, fire-and-forget with no acks. The `gossip` handler merges what it receives into its set. Merging is a set union, so duplicates and reordering are harmless, and because values keep being re-sent, a dropped message is covered by a later round.
- **Node state**: node ID, cluster membership, neighbours and seen values live in a thread-safe `SwirlStore`.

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
├── utils/              handler lookup helpers
└── store/              shared node state
```

## License

See [LICENSE](LICENSE).
