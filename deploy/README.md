# Deploy

Deployment configurations for NovaPlay.

## Docker Compose (Development)

```bash
cd deploy/docker
docker compose up -d
```

Services:
- MySQL: 3306
- Redis: 6379
- RabbitMQ: 5672 (Management: 15672)
- Nacos: 8848
- Elasticsearch: 9200
- MinIO: 9000 (Console: 9001)
