# AI Study Assistant

React + Express study assistant for questions, note summaries, quiz generation, task planning, progress tracking, recommendations, and theme settings.

## Run the Frontend

```bash
npm install
npm start
```

Open:

```text
http://localhost:5173/
```

## Run the Real AI Backend

Create a `.env` file in the project root:

```env
OPENAI_API_KEY=your_openai_api_key_here
OPENAI_MODEL=gpt-4.1-mini
PORT=3001
```

Start the backend in one terminal:

```bash
npm run server
```

Start the React app in another terminal:

```bash
npm start
```

Then go to the AI Assistant page and ask a question. The frontend sends the question to:

```text
POST /api/ai
```

The Express backend calls the OpenAI API and returns the answer.

The same backend route also supports:

```text
mode: answer
mode: summary
mode: quiz
```

## Check Backend Status

Open:

```text
http://localhost:3001/api/health
```

`hasApiKey` should be `true` when your `.env` file is set correctly.
