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