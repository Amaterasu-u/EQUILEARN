import { app } from './app.js';

const PORT = process.env.PORT || 4000;

app.listen(PORT, () => {
  console.log(`[EquiLearn API] Running on http://localhost:${PORT}`);
});

export { app };
