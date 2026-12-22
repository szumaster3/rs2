# Docker command reference

**WSL2**

Start WSL from Windows.

```bash
wsl
```

Shut down WSL2 and its containers from Windows.

```bash
wsl --shutdown
```

Navigate to the repository root.

```bash
cd /mnt/c/Users/szuma/Documents/GitLab/rs2
```

Start the Docker daemon.

```bash
sudo service docker start
```

___

**RS2**

Start the server in the background.

```bash
docker compose up -d rs2
```

Stop the server.

```bash
docker compose stop rs2
```

Restart the server.

```bash
docker compose restart rs2
```

Follow the server logs.

```bash
docker compose logs -f rs2
```

Attach to the server console.

```bash
docker attach rs2-server
```

Detach from the console without stopping the server.

```text
Ctrl+P, Ctrl+Q
```

___

**MAVEN**

Create the Maven dependency volume.

```bash
docker volume create rs2-maven-cache
```

Create the build output volume.

```bash
docker volume create rs2-maven-target
```

Build the server image.

```bash
docker compose build rs2
```

Perform a clean build without tests.

```bash
docker compose run --rm maven mvn clean package -Dmaven.test.skip=true
```

Perform an incremental build.

```bash
docker compose run --rm maven
```

Stop the server, build the changes and start it again.

```bash
docker compose stop rs2
docker compose run --rm maven && docker compose up -d rs2
```

Measure the build time.

```bash
time docker compose run --rm maven
```

___

**TESTS**

Run all tests with the server stopped.

```bash
docker compose stop rs2
docker compose run --rm maven mvn test
```

Run a specific test class.

```bash
docker compose run --rm maven mvn test -Dtest=QuickChatTests
```

Run previously compiled tests without recompiling.

```bash
docker compose run --rm maven mvn surefire:test
```

___

**MARIA_DB**

Start the database and wait until it is healthy.

```bash
docker compose up -d --wait db
```

Start the server with the database after the database is ready.

```bash
docker compose --profile database up -d
```

Stop the database.

```bash
docker compose stop db
```

View MariaDB logs.

```bash
docker compose logs -f db
```

Connect to the database.

```bash
docker compose exec db mariadb -u rs2 -p global
```

List available databases.

```sql
SHOW DATABASES;
```

List tables.

```sql
SHOW TABLES;
```

Display the contents of the worlds table.

```sql
SELECT * FROM worlds;
```

Exit the MariaDB console.

```sql
exit;
```

___

**DOCKER_MANAGEMENT**

List running containers.

```bash
docker ps
```

List all containers, including stopped ones.

```bash
docker ps -a
```

Check the project container status.

```bash
docker compose ps -a
```

Monitor resource usage of all running containers.

```bash
docker stats
```

Monitor RS2 server resource usage.

```bash
docker stats rs2-server
```

List available images.

```bash
docker images
```

List available volumes.

```bash
docker volume ls
```

Inspect the MariaDB volume location.

```bash
docker volume inspect rs2-mariadb-data
```

Check Docker disk usage.

```bash
docker system df
```

Validate the Compose configuration.

```bash
docker compose config
```

Remove the stopped server container without deleting its volumes.

```bash
docker rm rs2-server
```

Stop all RS2 and MariaDB services.

```bash
docker compose --profile database stop
```

Remove project containers and network while preserving volumes.

```bash
docker compose --profile database down
```

___

**PORTAINER**

Create the Portainer configuration volume.

```bash
docker volume create portainer_data
```

Install and start Portainer.

```bash
docker run -d \
  --name portainer \
  --restart unless-stopped \
  -p 127.0.0.1:9443:9443 \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v portainer_data:/data \
  portainer/portainer-ce:lts
```

Open the management panel in your browser. [https://localhost:9443](https://localhost:9443)