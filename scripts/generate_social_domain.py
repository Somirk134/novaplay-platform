#!/usr/bin/env python3
"""Generate Social Domain v1.0 sources aligned with docs/002 §22 and docs/003 §5.10."""
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social")
API = ROOT / "novaplay-module-social-api" / "src" / "main" / "java" / "com" / "novaplay" / "module" / "social"
BIZ = ROOT / "novaplay-module-social-biz" / "src" / "main" / "java" / "com" / "novaplay" / "module" / "social"
TEST = ROOT / "novaplay-module-social-biz" / "src" / "test" / "java" / "com" / "novaplay" / "module" / "social"

def w(path: Path, content: str):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content.lstrip("\n") if content.startswith("\n") else content, encoding="utf-8")
    print("wrote", path.relative_to(ROOT))

# ───────────────────────── API POM / BIZ POM ─────────────────────────
w(ROOT / "novaplay-module-social-api" / "pom.xml", '''<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-social</artifactId>
        <version>${revision}</version>
    </parent>
    <artifactId>novaplay-module-social-api</artifactId>
    <name>NovaPlay Module social API</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
    </dependencies>
</project>
''')

w(ROOT / "novaplay-module-social-biz" / "pom.xml", '''<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-social</artifactId>
        <version>${revision}</version>
    </parent>
    <artifactId>novaplay-module-social-biz</artifactId>
    <name>NovaPlay Module social BIZ</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-social-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-governance-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-security</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mybatis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mq</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct-processor</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok-mapstruct-binding</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>0.8.12</version>
                <executions>
                    <execution>
                        <goals><goal>prepare-agent</goal></goals>
                    </execution>
                    <execution>
                        <id>report</id>
                        <phase>test</phase>
                        <goals><goal>report</goal></goals>
                        <configuration>
                            <excludes>
                                <exclude>**/persistence/dataobject/**</exclude>
                                <exclude>**/persistence/mapper/**</exclude>
                                <exclude>**/package-info.class</exclude>
                            </excludes>
                        </configuration>
                    </execution>
                    <execution>
                        <id>check</id>
                        <phase>verify</phase>
                        <goals><goal>check</goal></goals>
                        <configuration>
                            <excludes>
                                <exclude>**/persistence/dataobject/**</exclude>
                                <exclude>**/persistence/mapper/**</exclude>
                                <exclude>**/package-info.class</exclude>
                            </excludes>
                            <rules>
                                <rule>
                                    <element>BUNDLE</element>
                                    <limits>
                                        <limit>
                                            <counter>LINE</counter>
                                            <value>COVEREDRATIO</value>
                                            <minimum>0.80</minimum>
                                        </limit>
                                    </limits>
                                </rule>
                            </rules>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
''')

print("POMs done")
print("ROOT", ROOT)
