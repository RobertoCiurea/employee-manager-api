# Functie pentru obtinerea token-ului JWT de la Provider-ul de identitate Keycloak (port 8180)
function Get-Token($user) {
  $r = curl.exe -s -X POST "http://localhost:8180/realms/ems-realm/protocol/openid-connect/token" `
    -H "Content-Type: application/x-www-form-urlencoded" `
    -d "grant_type=password" -d "client_id=ems-swagger" -d "username=$user" -d "password=demo123"
  ($r | ConvertFrom-Json).access_token
}

# Funcie pentru modularizarea apelurilor API
function Call-Api($Method, $Path, $Token, $Body = $null) {
  $p = @{ Method = $Method; Uri = "http://localhost:8080$Path"; Headers = @{ Authorization = "Bearer $Token" }; UseBasicParsing = $true }
  if ($Body) { $p.ContentType = "application/json"; $p.Body = ($Body | ConvertTo-Json) }
  try {
    $r = Invoke-WebRequest @p
    "$Method $Path -> $([int]$r.StatusCode) $($r.Content)"
  } catch {
    "$Method $Path -> $([int]$_.Exception.Response.StatusCode)"
  }
}

$admin = Get-Token "admin"; $mgrA = Get-Token "manager-a"; $empA = Get-Token "emp-a1"

# Citire (liste filtrate)
Call-Api GET "/api/teams" $admin
Call-Api GET "/api/teams" $mgrA
Call-Api GET "/api/employees" $mgrA
Call-Api GET "/api/employees" $empA
Call-Api GET "/api/tasks" $admin
Call-Api GET "/api/tasks" $empA

# Citire după id
Call-Api GET "/api/tasks/1" $empA
Call-Api GET "/api/tasks/3" $empA
Call-Api GET "/api/tasks/3" $mgrA
Call-Api GET "/api/tasks/999" $mgrA

# Cele trei apeluri BOLA din Pasul 4, acum blocate
Call-Api PATCH "/api/tasks/3/status" $mgrA @{ status = "DONE" }
Call-Api PATCH "/api/tasks/3/status" $empA @{ status = "DONE" }
Call-Api PUT "/api/tasks/4" $mgrA @{ title = "Hijacked by manager A"; teamId = 1 }

# Cazuri permise și limite fine
Call-Api PATCH "/api/tasks/1/status" $empA @{ status = "DONE" }
Call-Api PATCH "/api/tasks/2/status" $empA @{ status = "DONE" }
Call-Api PATCH "/api/tasks/2/status" $mgrA @{ status = "IN_PROGRESS" }
Call-Api PUT "/api/tasks/1" $mgrA @{ title = "Prepare quarterly report"; teamId = 2 }
Call-Api POST "/api/tasks" $mgrA @{ title = "Task in other team"; teamId = 2 }
Call-Api POST "/api/tasks" $mgrA @{ title = "Task in own team"; teamId = 1; assigneeId = 4 }
Call-Api POST "/api/employees" $mgrA @{ keycloakSub = [guid]::NewGuid().ToString(); fullName = "Intruder"; email = "intruder@ems.local"; teamId = 2 }
Call-Api POST "/api/employees" $mgrA @{ keycloakSub = [guid]::NewGuid().ToString(); fullName = "New A Member"; email = "new.a@ems.local"; teamId = 1 }

# Admin nu e restricționat
Call-Api PATCH "/api/tasks/3/status" $admin @{ status = "IN_PROGRESS" }

# Formatul erorii
curl.exe -s -H "Authorization: Bearer $empA" http://localhost:8080/api/tasks/3


$admin = Get-Token "admin"; $mgrA = Get-Token "manager-a"; $empA = Get-Token "emp-a1"

Call-Api POST  "/api/teams" $admin @{ name = "Team C" }
Call-Api POST  "/api/tasks" $mgrA @{ title = "Audit demo task"; teamId = 1; assigneeId = 4 }
Call-Api PATCH "/api/tasks/1/status" $empA @{ status = "TODO" }
Call-Api GET   "/api/tasks/3" $empA
Call-Api POST  "/api/teams" $mgrA @{ name = "Team D" }
Call-Api GET   "/api/audit/logs" $mgrA
Call-Api PATCH "/api/tasks/3/status" $mgrA @{ status = "TODO" }