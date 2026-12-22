# Java Network Protocols study

Code for the book *Java Network Protocols* (volume 2; volume 1 is [java-security-study](https://github.com/bytemania/java-security-study)). Java 25, Gradle 9 (Kotlin DSL), Bouncy Castle 1.87 (`bcprov`, `bcpkix`, `bcutil`, `bctls`, `bcpg`, `bcjmail`), JUnit 5.

Notes (LaTeX): [java-network-protocols-notes](https://github.com/bytemania/java-network-protocols-notes). The book is a draft: only chapter 1 is written, and one module is added per chapter as it is finished.

## Layout

    settings.gradle.kts          lists the modules and includes build-logic
    gradle/libs.versions.toml    all versions
    build-logic/                 convention plugin `study.java-conventions`
    chapter01-network/           Chapter 1: Getting Started (package com.net.ch1)
      scripts/                   shell demos for netcat, lsof/netstat, concurrency, and limits

## Commands

    ./gradlew build                                    # compile and test everything
    ./gradlew :chapter01-network:run                   # BcProviderCheck

All Chapter 1 programs have sensible defaults (loopback `127.0.0.1`, port `7070`) so they can be run directly from the IDE or terminal without arguments, or with explicit arguments:

    java chapter01-network/src/main/java/com/net/ch1/EchoServer.java
    java chapter01-network/src/main/java/com/net/ch1/EchoClient.java

Shell demos for the Chapter 1 command-line listings:

    ./chapter01-network/scripts/demo-echo-and-netcat.sh
    ./chapter01-network/scripts/demo-watch-sockets.sh
    ./chapter01-network/scripts/demo-two-clients.sh
    ./chapter01-network/scripts/demo-hardened.sh

Chapter 1 programs use the loopback address only.

A JDK 25 must be installed locally. Licence: MIT.
