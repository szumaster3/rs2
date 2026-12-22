# rs2

Single-player RuneScape server, revision 578 (2009-12-21), forked from [2009scape](https://gitlab.com/2009scape/2009scape).

> Not affiliated with Jagex or the 2009scape team. Support is limited to this fork's issue tracker.

## Requirements

| Component | Notes                             |
|-----------|-----------------------------------|
| JDK       | 11 (Adoptium)                     |
| Git LFS   | Required                          |
| Maven     | Wrapper included                  |
| Docker    | Optional, with Compose v2         |
| WSL2      | Recommended for Docker on Windows |

**Windows:** enable Developer Mode before cloning (symlink support).

## Setup

```bash
git clone https://gitlab.com/single-player/rs2.git
cd rs2
git lfs pull
```

## Build

```bash
cd Server
../mvnw clean package -DskipTests
```

On Windows, use `..\mvnw.cmd`.

## Run

From `Server/`:

```bash
java -jar target/Server-1.0.0-jar-with-dependencies.jar
```

- Configuration: `worldprops/default.conf`
- Data: `data/`
- RSA key: `data/private.pem`

## Docker

Run all commands from `Server/`, using WSL2 on Windows.

### Initial setup

```bash
docker volume create rs2-maven-cache
docker volume create rs2-maven-target
docker compose build rs2
docker compose run --rm maven mvn clean package -Dmaven.test.skip=true
```

> [!NOTE]
> The first build may take longer due to dependency downloads and compilation.

### Rebuild

```bash
docker compose stop rs2
docker compose run --rm maven && docker compose up -d rs2
```

### Remote debugging

Select `RS2 Docker Debug` in IntelliJ IDEA and press `Shift+F9`.

| Port  | Purpose              |
|-------|----------------------|
| 43595 | Game server          |
| 5005  | Remote JVM debugging |

Both ports are bound to localhost.

### Persistent storage

| Storage              | Purpose                             |
|----------------------|-------------------------------------|
| `rs2-maven-cache`    | Maven dependencies                  |
| `rs2-maven-target`   | Build outputs and compilation cache |
| `Server/data/`       | Game data and player saves          |
| `Server/worldprops/` | Server configuration                |

### Docker daemon

If Docker is not running under WSL2:

```bash
sudo service docker start
```

### Tests

```bash
docker compose stop rs2
docker compose run --rm maven mvn test
```

## License

[AGPL-3.0](LICENSE), inherited from upstream.
