# jdriven_code_assignment

## Load Example Products

Start the application and PostgreSQL:

```bash
docker compose up --build
```

The application is available at:

```text
http://localhost:8080/products
```

Docker Compose starts two application/database pairs:

```text
app  -> http://localhost:8080, PostgreSQL on localhost:5432
app2 -> http://localhost:8081, PostgreSQL on localhost:5433
```

Inside the Docker network, the Java apps can call each other with:

```text
app  calls app2 at http://app2:8080
app2 calls app  at http://app:8080
```

These peer URLs are also available as the `PEER_BASE_URL` environment variable in each app container.

Load the example product bodies from `data/example-products.json`:

```bash
bash scripts/load-products.sh
```

On Windows PowerShell you can also run:

```powershell
.\scripts\load-products.ps1
```

The scripts post each JSON object to:

```text
POST http://localhost:8080/products
```

After loading, view all products:

```text
http://localhost:8080/products
```

Search products:

```text
http://localhost:8080/products?query=wireless mouse
```
