#!/usr/bin/env bash
# CI has no Unsplash key, so this checks that the app starts and says what is missing.
source "$(dirname "$0")/lib.sh"

launch
shot missing-key "Add UNSPLASH_ACCESS_KEY to local.properties and build the app again."
