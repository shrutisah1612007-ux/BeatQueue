import mongoose from 'mongoose';
const playlistSchema = new mongoose.Schema({
  name: { type: String, required: true, unique: true, trim: true },
  songs: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Song' }]
}, { timestamps: true });
export default mongoose.model('Playlist', playlistSchema);
