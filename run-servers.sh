#!/bin/bash

echo "Starting all Uber Microservices..."

PIDS=()

for dir in */ ; do
    if [ -f "$dir/pom.xml" ]; then
        echo "Starting service in $dir..."
        cd "$dir"
        # Using mvn spring-boot:run to start the service
        mvn spring-boot:run &
        # Store the process ID to kill it later
        PIDS+=($!)
        cd ..
    fi
done

if [ ${#PIDS[@]} -eq 0 ]; then
    echo "No Spring Boot services found (no pom.xml in subdirectories)."
    exit 1
fi

echo "================================================="
echo "All services started with PIDs: ${PIDS[*]}"
echo "Press Ctrl+C to stop all services."
echo "================================================="

# Properly handle Ctrl+C to terminate all the background processes
trap "echo -e '\nStopping all services...'; kill ${PIDS[*]}; exit" SIGINT SIGTERM

# Wait for all background processes to keep the script running
wait
