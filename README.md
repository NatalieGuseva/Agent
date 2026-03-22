# 🤖 Multi-Agent Code Generator

Spring Boot приложение с multi-agent архитектурой на основе **Spring AI + LangGraph4j + Ollama**.
Агенты автоматически генерируют полный код Spring Boot backend и React frontend по текстовому описанию задачи.

## 🏗️ Архитектура
```
Запрос → AgentController → LangGraph4j граф → BackendAgent → FrontendAgent → Файлы на диск
```

### Агенты
- **BackendAgent** — генерирует Java/Spring Boot код (контроллеры, сервисы, entity, репозитории)
- **FrontendAgent** — генерирует React/JSX код (компоненты, хуки, fetch/axios)
- **GraphConfig** — настраивает граф выполнения: START → backend → frontend → END
- **AppAgentState** — общий state между агентами (taskDescription, backendCode, frontendCode)

## 🛠️ Стек технологий

| Технология | Версия | Назначение |
|---|---|---|
| Java | 21 | Основной язык |
| Spring Boot | 3.4.4 | Фреймворк |
| Spring AI | 1.1.2 | Интеграция с LLM |
| LangGraph4j | 1.8.7 | Multi-agent граф |
| Ollama | latest | Локальный LLM сервер |
| qwen2.5-coder:7b | 7B | Модель для генерации кода |

## ⚙️ Требования

- Java 21+
- Maven 3.8+
- [Ollama](https://ollama.com) установлен и запущен
- Модель загружена: `ollama pull qwen2.5-coder:7b`
- RAM: минимум 8 ГБ (модель занимает ~5 ГБ)

## 🚀 Запуск

### 1. Запусти Ollama
```bash
# Windows
Start-Process "C:\Users\PC\AppData\Local\Programs\Ollama\ollama.exe" -ArgumentList "serve"

# Linux/Mac
ollama serve
```

### 2. Загрузи модель в память
```bash
curl http://localhost:11434/api/generate -d '{
  "model": "qwen2.5-coder:7b",
  "prompt": "hello",
  "stream": false
}'
```

### 3. Запусти приложение
```bash
./mvnw spring-boot:run
```

Приложение стартует на `http://localhost:8081`

## 📡 API

### Запустить генерацию кода|проверка в Postman
```http
POST /api/agent/run
Content-Type: application/json

{
  "task": "Создай TODO приложение: Spring Boot backend + React frontend"
}
```

Ответ (мгновенно):
```json
{
  "jobId": "uuid-xxxx-xxxx",
  "status": "running"
}
```

### Проверить статус
```http
GET /api/agent/result/{jobId}
```

Пока работает:
```json
{ "status": "running" }
```

Когда готово:
```json
{
  "status": "done",
  "backendFile": "C:\\Users\\PC\\Desktop\\generated\\Backend.java",
  "frontendFile": "C:\\Users\\PC\\Desktop\\generated\\App.jsx"
}
```

## 📁 Структура проекта
```
Agent/
├── src/main/java/org/example/
│   ├── AgentApplication.java        # Точка входа
│   └── agents/
│       ├── AgentController.java     # REST API + async job management
│       ├── AgentState.java          # Базовый state
│       ├── AppAgentState.java       # State с полями задачи и кода
│       ├── BackendAgent.java        # Агент генерации Java/Spring кода
│       ├── FrontendAgent.java       # Агент генерации React кода
│       └── GraphConfig.java         # Конфигурация LangGraph4j графа
├── src/main/resources/
│   └── application.yml              # Настройки Ollama, порт, keep-alive
└── pom.xml
```

## ⚙️ Конфигурация (application.yml)
```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5-coder:7b
          temperature: 0.2
          num-predict: 2048
          keep-alive: 60m

server:
  port: 8081
```

## 📝 Сгенерированные файлы

Результат сохраняется в `C:/Users/PC/Desktop/generated/`:
- `Backend.java` — полный Spring Boot код
- `App.jsx` — полный React компонент

## ⚠️ Известные ограничения

- Работает на **CPU** (без GPU) — генерация занимает 5–15 минут
- Один запрос за раз — параллельные запросы замедляют генерацию
- Модель выгружается из памяти если не используется (решается через `keep-alive`)

## 💡 Советы

- в Postman не нажимай Send повторно пока идёт генерация — проверяй статус через GET
- Держи Ollama запущенной в фоне перед стартом приложения
- Для более быстрой генерации используй модель `qwen2.5-coder:1.5b` (меньше качество)