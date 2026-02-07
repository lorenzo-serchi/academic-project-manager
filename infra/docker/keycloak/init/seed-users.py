#  SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
#  SPDX-License-Identifier: MIT

# !/usr/bin/env python3
#
#
import csv
import os

import requests

keycloak_root_url = os.getenv("KEYCLOAK_URL", "http://localhost:8080")
kc_admin_user = os.getenv("KC_ADMIN_USERNAME", "admin")
kc_admin_pass = os.getenv("KC_ADMIN_PASSWORD", "admin")
realm = os.getenv("KC_REALM", "dev")
realm_roles_map = None
users_csv_file = "users.csv"


def get_realm_role_id(admin_token, role_name):
  global realm_roles_map
  if realm_roles_map is None:
    resp = requests.get(
      f"{keycloak_root_url}/admin/realms/{realm}/roles",
      headers={"Authorization": f"Bearer {admin_token}"})
    resp.raise_for_status()
    realm_roles = resp.json()
    realm_roles_map = {role["name"] : role["id"] for role in realm_roles}
  return realm_roles_map.get(role_name)


def get_admin_token():
  response = requests.post(
    f"{keycloak_root_url}/realms/master/protocol/openid-connect/token",
    data={
      "grant_type": "password",
      "client_id": "admin-cli",
      "username": kc_admin_user,
      "password": kc_admin_pass
    }
  )
  response.raise_for_status()
  return response.json()["access_token"]


def create_user(admin_token, user):
  username=user["username"]
  print(f"Creating user: {username}")
  auth_headers = {"Authorization": f"Bearer {admin_token}"}
  resp = requests.post(
    f"{keycloak_root_url}/admin/realms/{realm}/users",
    headers=auth_headers,
    json={
      "username": username,
      "credentials": [
        {"type": "password", "value": user["password"], "temporary": False}],
      "email": user["email"],
      "firstName": user["first_name"],
      "lastName": user["last_name"],
      "realmRoles": ["professor"],
      "enabled": True,
    }
  )
  if resp.status_code == 409:
    print(f"User '{username}' already exists. Skipping.")
    return
  resp.raise_for_status()

  user_id = resp.headers["Location"].rstrip("/").split("/")[-1]
  role_name = user["role"]
  role_id = get_realm_role_id(admin_token, role_name)
  requests.post(
    f"{keycloak_root_url}/admin/realms/{realm}/users/{user_id}/role-mappings/realm",
    headers=auth_headers,
    json=[
      {
        "id": role_id,
        "name": role_name
      }]
  ).raise_for_status()


def main():
  admin_token = get_admin_token()
  with open(users_csv_file, "r", newline='') as f:
    users_csv = csv.DictReader(f)
    for user_row in users_csv:
      create_user(admin_token, user_row)


if __name__ == "__main__":
  main()
