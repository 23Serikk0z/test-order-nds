# Test Backend - Java Spring

## Описание

Минималистичный backend-сервис для управления заказами и товарами.  
Особенности:


- ВНИМАНИЕ ИСПОЛЬЗУЕТСЯ ВИРТУАЛЬНЫЕ ТРЕДЫ В application.yml
JAVA 21 MS
SPRING BOOT 3.5.10;
POSTGRES 16


- Работа с PostgreSQL через JPA/Hibernate
- Корректная работа при конкурентных запросах
- Atomic резервирование товаров
- Интеграционный тест с Testcontainers
- Простая метрика и логирование
- Тест контейнеры(Тест на создание);

---

## Сущности

**Product**

- id (Long)
- sku (String, уникальный)
- name (String)
- stock_total (int)
- stock_reserved (int)

**Order**

- id (Long)
- status (NEW / CONFIRMED / CANCELLED)
- created_at (timestamp)

**OrderItem**

- order_id (Long)
- product_id (Long)
- qty (int)

---

## API (REST)

### 1. Создание заказа

POST /orders
Content-Type: application/json

[
{ "productId": 1, "qty": 2 },
{ "productId": 2, "qty": 1 }
]

- Резервирует stock
- Если недостаточно товара → `409 Conflict` (atomic)

### 2. Подтверждение заказа


- Переводит заказ в `CONFIRMED`
- Резерв остаётся, stock_total не меняется

### 3. Отмена заказа


- Переводит заказ в `CANCELLED`
- Снимает резерв: `stock_reserved -= qty`

### 4. Low stock



- Показывает товары с остатком < N (N настраивается в application.yml stock.low)

### 5. Метрики


GET /metrics/simple


Пример ответа:


{
  "successOrders": 120,
  "stockConflicts": 30,
  "averageDurationMs": 250,
  "p95Ms": 450
}


TestContainer: разные треды;

2026-02-10T14:32:47.932+05:00  INFO 30444 --- [order] [ool-2-thread-16] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.937+05:00  INFO 30444 --- [order] [ool-2-thread-21] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.943+05:00  INFO 30444 --- [order] [ool-2-thread-17] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.948+05:00  INFO 30444 --- [order] [pool-2-thread-9] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.953+05:00  INFO 30444 --- [order] [ool-2-thread-12] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.959+05:00  INFO 30444 --- [order] [pool-2-thread-6] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.964+05:00  INFO 30444 --- [order] [pool-2-thread-1] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.968+05:00  INFO 30444 --- [order] [ool-2-thread-23] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.973+05:00  INFO 30444 --- [order] [ool-2-thread-22] k.s.o.a.implementations.OrderService     : Order has been created
2026-02-10T14:32:47.977+05:00  INFO 30444 --- [order] [ool-2-thread-24] k.s.o.a.implementations.OrderService     : Order has been created
Успешно: 10
Неуспешно: 40


HEY запросы:
CODE -- 201: CREATED
CODE -- 409: CONFLICT


danabek@DANABEK-PC:/mnt/c/Users/h0bbe/Downloads$ hey -n 9000 -c 300 -q 300 -m POST \
-H "Content-Type: application/json" \
-d '[{"productId":1,"qty":1}]' \
http://192.168.10.6:8888/orders

Summary:
Total:        7.4690 secs
Slowest:      1.4861 secs
Fastest:      0.0040 secs
Average:      0.2418 secs
Requests/sec: 1204.9736

Total data:   267000 bytes
Size/request: 29 bytes

Response time histogram:
0.004 [1]     |
0.152 [558]   |■■■
0.300 [7295]  |■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
0.449 [689]   |■■■■
0.597 [139]   |■
0.745 [75]    |
0.893 [36]    |
1.041 [118]   |■
1.190 [77]    |
1.338 [2]     |
1.486 [10]    |


Latency distribution:
10%% in 0.1820 secs
25%% in 0.1895 secs
50%% in 0.2087 secs
75%% in 0.2375 secs
90%% in 0.3617 secs
95%% in 0.4525 secs
99%% in 1.0414 secs

Details (average, fastest, slowest):
DNS+dialup:   0.0003 secs, 0.0000 secs, 0.0713 secs
DNS-lookup:   0.0000 secs, 0.0000 secs, 0.0000 secs
req write:    0.0001 secs, 0.0000 secs, 0.0686 secs
resp wait:    0.2408 secs, 0.0038 secs, 1.4726 secs
resp read:    0.0001 secs, 0.0000 secs, 0.0025 secs

Status code distribution:
[201] 100 responses
[409] 8900 responses


