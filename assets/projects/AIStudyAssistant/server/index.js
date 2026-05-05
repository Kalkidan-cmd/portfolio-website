import 'dotenv/config';
import express from 'express';
import cors from 'cors';

const app = express();
const port = process.env.PORT || 3001;

app.use(cors());
app.use(express.json({ limit: '1mb' }));

app.get('/api/health', (req, res) => {
  res.json({
    ok: true,
    hasApiKey: Boolean(process.env.OPENAI_API_KEY),
    model: process.env.OPENAI_MODEL || 'gpt-4.1-mini',
  });
});

app.post('/api/ai', async (req, res) => {
  const { mode, input } = req.body;

  if (!input || typeof input !== 'string') {
    return res.status(400).json({ error: 'Please enter a question or notes text.' });
  }

  if (!process.env.OPENAI_API_KEY) {
    return res.status(503).json({
      error: 'Missing OPENAI_API_KEY. Create a .env file and add your OpenAI API key.',
    });
  }

  const prompts = {
    answer: `Answer this academic question clearly for a university student. Include an example when helpful:\n\n${input}`,
    summary: `Summarize these study notes into concise bullet points and include the key terms:\n\n${input}`,
    quiz: `Create a study quiz from this topic or notes. Include 5 multiple-choice questions, the correct answers, and a short revision tip:\n\n${input}`,
  };

  const prompt = prompts[mode] || prompts.answer;

  try {
    const response = await fetch('https://api.openai.com/v1/responses', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${process.env.OPENAI_API_KEY}`,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        model: process.env.OPENAI_MODEL || 'gpt-4.1-mini',
        input: [
          {
            role: 'system',
            content:
              'You are an academic study assistant. Give accurate, clear, student-friendly answers. Use examples, short structure, and revision tips when useful.',
          },
          {
            role: 'user',
            content: prompt,
          },
        ],
      }),
    });

    const data = await response.json();

    if (!response.ok) {
      if (response.status === 401) {
        return res.status(401).json({
          error: 'OpenAI API key is invalid. Add a valid key in the .env file and restart the backend server.',
        });
      }

      return res.status(response.status).json({
        error: data.error?.message || 'AI request failed.',
      });
    }

    res.json({
      text:
        data.output_text ||
        data.output?.flatMap((item) => item.content || []).map((part) => part.text).join('\n') ||
        'No response text returned.',
    });
  } catch (error) {
    res.status(500).json({ error: error.message || 'Server error.' });
  }
});

app.listen(port, () => {
  console.log(`AI Study Assistant API running on http://localhost:${port}`);
});
