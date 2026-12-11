# rs2

Single-player RuneScape server, revision 578 (2009-12-21), forked from [2009scape](https://gitlab.com/2009scape/2009scape).

> Not affiliated with Jagex or the 2009scape team. Upstream does not support self-hosted servers. Support for this fork is limited to its issue tracker.

## Requirements

| Component | Notes                                   |
|-----------|-----------------------------------------|
| JDK       | 11 (Adoptium)                           |
| Git LFS   | Required for large files                |
| Maven     | Not required, wrapper (`mvnw`) included |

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
../mvnw clean package -DskipTests    # Windows: ..\mvnw.cmd
```

Output: `Server/target/Server-1.0.0-jar-with-dependencies.jar`

## Run

From `Server/`:

```bash
java -jar target/Server-1.0.0-jar-with-dependencies.jar
```

- `worldprops/default.conf` and `data/` are resolved relative to the working directory.
- RSA login uses `data/private.pem`.

## License

[AGPL-3.0](LICENSE), inherited from upstream.