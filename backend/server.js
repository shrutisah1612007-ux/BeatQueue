import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import mongoose from 'mongoose';
import api from './routes/api.js';
const app = express();
app.use(cors()); app.use(express.json());
app.get('/api/health', (_req, res) => res.json({ status: 'ok', app: 'BeatQueue API' }));
app.use('/api', api);
app.use((err, _req, res, _next) => {
  console.error(err);
  if (err.code === 11000) return res.status(409).json({ message: 'That ID or playlist name already exists.' });
  if (err.name === 'ValidationError' || err.name === 'CastError') return res.status(400).json({ message: err.message });
  res.status(500).json({ message: 'Server error. Check the backend terminal.' });
});
const PORT = process.env.PORT || 5000;
try {
  await mongoose.connect(process.env.MONGO_URI || 'mongodb://127.0.0.1:27017/beatqueue');
  console.log('MongoDB connected');
  app.listen(PORT, () => console.log(`BeatQueue API running at http://localhost:${PORT}`));
} catch (error) { console.error('MongoDB connection failed. Start MongoDB and check MONGO_URI.', error.message); process.exit(1); }
