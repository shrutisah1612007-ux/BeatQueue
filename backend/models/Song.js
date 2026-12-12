import mongoose from 'mongoose';
const songSchema = new mongoose.Schema({
  songId: { type: String, required: true, unique: true, trim: true },
  title: { type: String, required: true, trim: true },
  artist: { type: String, required: true, trim: true },
  genre: { type: String, required: true, trim: true },
  duration: { type: Number, required: true, min: 10 },
  playCount: { type: Number, default: 0, min: 0 }
}, { timestamps: true });
export default mongoose.model('Song', songSchema);
