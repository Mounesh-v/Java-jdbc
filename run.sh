#!/bin/bash
# Run Hotel Management System
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"
java -jar HotelMS.jar
