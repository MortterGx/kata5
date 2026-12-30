param(
    [string]$BaseUrl = "http://127.0.0.1:8080",
    [int]$Requests = 8
)

foreach ($route in @("/api/v1/books", "/api/v2/books")) {
    Write-Output "=== $route ($Requests peticiones) ==="
    $counts = @{}
    for ($i = 1; $i -le $Requests; $i++) {
        $resp = Invoke-WebRequest -Uri "$BaseUrl$route" -UseBasicParsing
        $node = $resp.Headers["X-Node"]
        if (-not $node) { $node = "(sin X-Node)" }
        if ($counts.ContainsKey($node)) { $counts[$node]++ } else { $counts[$node] = 1 }
        Write-Output "  #$i -> HTTP $($resp.StatusCode) | X-Node: $node"
    }
    Write-Output "  Resumen:"
    $counts.GetEnumerator() | Sort-Object Name | ForEach-Object {
        Write-Output "    $($_.Key): $($_.Value)"
    }
}
