#!/bin/zsh
# Stores the Jira API token from the clipboard in the macOS Keychain and verifies it against Jira.
# The token is never printed, never written to a file, never stored in shell history.
#
# Usage: 1) copy the token from https://id.atlassian.com/manage-profile/security/api-tokens
#        2) zsh scripts/store-jira-token.sh

SERVICE="playwright-lab-jira-token"
token="$(pbpaste | tr -d '[:space:]')"     # strip any stray newline/space from the copy

# Clipboard may hold something else (e.g. you copied this command after the token): ask instead.
if [[ "$token" != ATATT* ]]; then
  echo "Clipboard doesn't hold a Jira token. Paste the token below and press Enter (input is hidden):"
  read -rs token                            # -s: no echo, -r: keep backslashes; no 128-char limit
  token="$(printf '%s' "$token" | tr -d '[:space:]')"
  echo
fi

# 1. Validate the SHAPE before storing anything (never the value).
if [[ "$token" != ATATT* ]]; then
  echo "✗ That is not an Atlassian API token (expected it to start with ATATT). Copy it again from Atlassian."
  exit 1
fi
if (( ${#token} < 150 )); then
  echo "✗ Token looks truncated (${#token} chars; Atlassian tokens are ~190). Copy the whole token again."
  exit 1
fi

# 2. Store it (create or update) under a name no other tool uses.
security add-generic-password -U -s "$SERVICE" -a "$USER" -w "$token" || { echo "✗ Keychain write failed"; exit 1; }
pbcopy < /dev/null                          # clear the clipboard
echo "✓ Stored in Keychain as '$SERVICE' (${#token} chars, starts ${token:0:5}); clipboard cleared"

# 3. Prove it works: who am I, according to Jira?
source ~/.zshrc 2>/dev/null
if [[ -z "$JIRA_BASE_URL" || -z "$JIRA_EMAIL" ]]; then
  echo "✗ JIRA_BASE_URL / JIRA_EMAIL not set in ~/.zshrc"; exit 1
fi
auth="Authorization: Basic $(printf '%s:%s' "$JIRA_EMAIL" "$token" | base64 | tr -d '\n')"
unset token
code=$(printf '%s\n' "$auth" | curl -s -o /tmp/jira-myself.$$ -w '%{http_code}' -H @- "$JIRA_BASE_URL/rest/api/3/myself")
if [[ "$code" == 200 ]]; then
  name=$(grep -o '"displayName":"[^"]*"' /tmp/jira-myself.$$ | cut -d'"' -f4)
  echo "✓ Jira accepted the token: signed in as $name"
else
  echo "✗ Jira returned HTTP $code. Check that JIRA_EMAIL is the email you log in to Atlassian with."
fi
rm -f /tmp/jira-myself.$$
