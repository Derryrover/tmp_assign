param(
    [string] $ProductsFile = "data/example-products.json",
    [string] $BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"

$endpoint = "$($BaseUrl.TrimEnd('/'))/products"
$products = Get-Content -Raw -Path $ProductsFile | ConvertFrom-Json
$total = $products.Count

for ($index = 0; $index -lt $total; $index++) {
    $product = $products[$index]
    $body = $product | ConvertTo-Json -Depth 20
    $saved = Invoke-RestMethod -Method Post -Uri $endpoint -ContentType "application/json" -Body $body
    "{0:D3}/{1} saved product id={2} name={3}" -f ($index + 1), $total, $saved.id, $product.name
}

"Loaded $total products into $endpoint"
