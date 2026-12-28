# Java Backend Lab

[Explore the recorded runs](https://wbdevkz.github.io/java-backend-lab/) · [Integration tests](src/test/java/lab/LabTest.java) · [Scenario inputs](src/main/java/lab/Lab.java)

Java 17–21 · Spring Boot · JDBC · H2. CI checks JDK 17 and 21 with a Java 17 compilation target.

Start with [wallet debits](src/main/java/lab/Debits.java). Eight requests arrive together. With one shared key, the wallet pays once. With eight independent keys, three payments fit. Check the balance and the individual outcomes, then change the amount in Lab.java and rerun the tests.

The service locks one wallet row before checking the request key and applying the debit in a single transaction. Successful keys are scoped to a wallet. A changed amount on a replay produces a conflict. Insufficient funds are not cached. Each run creates and removes its own wallet.

## Run locally

Use Maven 3.9 and JDK 17 or 21. Run the following in the repository root.

```sh
mvn verify
npm install --ignore-scripts --no-save jsdom@24
node ui.cjs
mvn spring-boot:run
```

Open http://127.0.0.1:8098/ for live execution, or call the API directly.

```sh
curl -X POST 'http://127.0.0.1:8098/api/run/Debits?alternate=true'
```

GitHub Pages replays outcomes exported with `mvn -Drecord=true test`. Worker numbers indicate submission order. Race winners can differ across runs.

## Compare two inputs

| Experiment | Decision under test |
|---|---|
| [Wallet](https://wbdevkz.github.io/java-backend-lab/#Debits) | Idempotency and concurrent funds checks |
| [Cloud](https://wbdevkz.github.io/java-backend-lab/#CloudQuota) | Atomic reservation within quota |
| [Pipeline](https://wbdevkz.github.io/java-backend-lab/#Pipeline) | Terminal state and attempt ordering |
| [Access](https://wbdevkz.github.io/java-backend-lab/#Access) | Explicit denial at an expiry boundary |
| [Reviews](https://wbdevkz.github.io/java-backend-lab/#ReviewQueue) | Single ownership under contention |
| [Releases](https://wbdevkz.github.io/java-backend-lab/#Releases) | Optimistic version checks after rollback |
| [Reconciliation](https://wbdevkz.github.io/java-backend-lab/#Reconciler) | Generation lag and ownership |
| [Maintenance](https://wbdevkz.github.io/java-backend-lab/#Maintenance) | Healthy replicas across zones |
| [Delivery](https://wbdevkz.github.io/java-backend-lab/#Delivery) | Priority among blocked tasks |

Independent portfolio exercises developed with Codex using synthetic inputs. Experiments run one at a time with concurrency inside the selected race. State is local and ephemeral. The infrastructure cases isolate decision logic and never contact a cluster. No real money is processed.
