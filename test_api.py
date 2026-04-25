import urllib.request
import json

def request(method, url, data=None):
    print(f"\n--- {method} {url} ---")
    req = urllib.request.Request(url, method=method)
    if data:
        req.add_header('Content-Type', 'application/json')
        data = json.dumps(data).encode('utf-8')
    try:
        with urllib.request.urlopen(req, data=data) as response:
            body = response.read().decode('utf-8')
            print(f"Status: {response.status}")
            if body:
                print(json.dumps(json.loads(body), indent=2))
            return json.loads(body) if body else None
    except urllib.error.HTTPError as e:
        body = e.read().decode('utf-8')
        print(f"Status: {e.code}")
        print(f"Error: {body}")
        return None

# 1. GET ALL
request("GET", "http://localhost:8080/users?sortedBy=email")

# 2. CREATE
new_user = {
  "email": "test_curl@mail.com",
  "name": "Test Curl",
  "phone": "+52 5512345678",
  "password": "mypassword123",
  "tax_id": "GOMP810101XYZ",
  "addresses": []
}
created = request("POST", "http://localhost:8080/users", new_user)

if created and 'id' in created:
    user_id = created['id']
    
    # 3. UPDATE
    request("PATCH", f"http://localhost:8080/users/{user_id}", {"name": "Updated Test Curl"})
    
    # Verify update
    request("GET", f"http://localhost:8080/users?filter=id+eq+{user_id}")
    
    # 4. DELETE
    request("DELETE", f"http://localhost:8080/users/{user_id}")

# 5. LOGIN
request("POST", "http://localhost:8080/login", {"taxId": "AARR990101XXX", "password": "7c4a8d09ca3762af61e59520943dc26494f8941b"})

