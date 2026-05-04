#!/bin/bash
export MAVEN_OPTS="-Dmaven.repo.local=.m2"
./mvnw clean compile test -pl core -Dtest=RunnerTest -o
