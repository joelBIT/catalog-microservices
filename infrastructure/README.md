# infrastructure

Shared infrastructure for the microservices.

## Kafka (local)
    docker compose up -d                    # broker on localhost:9092
    docker compose --profile ui up -d       # also starts the web UI on http://localhost:8090
    docker compose down                     # stop, keep data
    docker compose down -v                  # stop and wipe all topics and messages

Services connect with KAFKA_BOOTSTRAP_SERVERS:
- running on the host (IDE, mvn): localhost:9092 (the default in their config)
- running in a container on the `platform` network: kafka:19092

Topics are created by the services themselves on startup (NewTopic beans).