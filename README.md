# jdriven_code_assignment

## Prerequisites

You need docker installed and the docker deamon running.   
To load the example data and start syncing you will also need bash.  
To inspect the endpoints a webbrowser will come in handy.  

## Overview

This repo contains a java application that exposes an /products endpoint.  
The docker files will run 2 instances of this application and also 2 instances of the postgres database. So each instance will have it's own database.  

The idea is that the instance running on 8080 will be the 'master'. 
The one on 8081 will be the 'clone'. 

## Start application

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

## Load Example Products

Load the example product bodies from `data/example-products.json`:

```bash
bash scripts/load-products.sh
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

## Syncing

Since the app on localhost:8080 now has all the data we would like is to sync to the app on localhost:8081. 

```bash
curl -X POST http://localhost:8081/startsync | jq
```

After this the the products should be synced to the app instance on localhost:8081. 

This should be visible on the following url:  

```text
http://localhost:8081/products
```