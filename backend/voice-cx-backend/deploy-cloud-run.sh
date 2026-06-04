#!/bin/bash
# Deploy from this directory (voice-cx-backend). Run in Google Cloud Shell or with gcloud installed.
set -euo pipefail
gcloud config set project "${PROJECT_ID:-voice-assistant-pilot}"
gcloud run deploy voice-cx-backend \
  --source . \
  --region "${REGION:-us-central1}" \
  --port 8080 \
  --allow-unauthenticated
