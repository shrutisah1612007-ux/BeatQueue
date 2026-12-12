import { Router } from 'express';
import Song from '../models/Song.js';
import Playlist from '../models/Playlist.js';
const router = Router();
const populate = { path: 'songs', options: { sort: { createdAt: 1 } } };

router.get('/songs', async (req, res, next) => {
  try {
    const { search = '' } = req.query;
    const escaped = search.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    const rx = new RegExp(escaped, 'i');
    res.json(await Song.find({ $or: [{ title: rx }, { artist: rx }, { genre: rx }, { songId: rx }] }).sort({ title: 1 }));
  } catch (e) { next(e); }
});
router.post('/songs', async (req, res, next) => {
  try { res.status(201).json(await Song.create(req.body)); }
  catch (e) { next(e); }
});
router.delete('/songs/:id', async (req, res, next) => {
  try {
    const song = await Song.findByIdAndDelete(req.params.id);
    if (!song) return res.status(404).json({ message: 'Song not found' });
    await Playlist.updateMany({}, { $pull: { songs: song._id } });
    res.json({ message: 'Song deleted from library and playlists' });
  } catch (e) { next(e); }
});
router.get('/playlists', async (_req, res, next) => {
  try { res.json(await Playlist.find().populate(populate).sort({ createdAt: 1 })); }
  catch (e) { next(e); }
});
router.post('/playlists', async (req, res, next) => {
  try { res.status(201).json(await Playlist.create({ name: req.body.name, songs: [] })); }
  catch (e) { next(e); }
});
router.delete('/playlists/:id', async (req, res, next) => {
  try { const p = await Playlist.findByIdAndDelete(req.params.id); if (!p) return res.status(404).json({ message: 'Playlist not found' }); res.json({ message: 'Playlist deleted' }); }
  catch (e) { next(e); }
});
router.post('/playlists/:id/songs', async (req, res, next) => {
  try {
    const [playlist, song] = await Promise.all([Playlist.findById(req.params.id), Song.findById(req.body.songId)]);
    if (!playlist || !song) return res.status(404).json({ message: 'Playlist or song not found' });
    if (!playlist.songs.some(id => id.equals(song._id))) playlist.songs.push(song._id);
    await playlist.save(); res.json(await playlist.populate(populate));
  } catch (e) { next(e); }
});
router.delete('/playlists/:id/songs/:songId', async (req, res, next) => {
  try { const p = await Playlist.findByIdAndUpdate(req.params.id, { $pull: { songs: req.params.songId } }, { new: true }).populate(populate); if (!p) return res.status(404).json({ message: 'Playlist not found' }); res.json(p); }
  catch (e) { next(e); }
});
router.post('/playlists/:id/smart-shuffle', async (req, res, next) => {
  try {
    const p = await Playlist.findById(req.params.id).populate(populate);
    if (!p) return res.status(404).json({ message: 'Playlist not found' });
    const queue = [...new Map(p.songs.map(s => [String(s._id), s])).values()];
    for (let i = queue.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [queue[i], queue[j]] = [queue[j], queue[i]]; }
    res.json({ playlist: p.name, queue, rule: 'Each unique song appears once before the next shuffle cycle.' });
  } catch (e) { next(e); }
});
router.post('/songs/:id/play', async (req, res, next) => {
  try { const s = await Song.findByIdAndUpdate(req.params.id, { $inc: { playCount: 1 } }, { new: true }); if (!s) return res.status(404).json({ message: 'Song not found' }); res.json(s); }
  catch (e) { next(e); }
});
router.post('/smart-playlists', async (req, res, next) => {
  try {
    const { genre, maxMinutes } = req.body;
    const cap = Number(maxMinutes) * 60;
    if (!genre || !Number.isFinite(cap) || cap < 60 || cap > 10800) return res.status(400).json({ message: 'Enter a genre and a duration from 1 to 180 minutes.' });
    const escapedGenre = genre.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    const matches = await Song.find({ genre: new RegExp(`^${escapedGenre}$`, 'i') }).sort({ playCount: -1 });
    let total = 0; const chosen = [];
    for (const song of matches) if (total + song.duration <= cap) { chosen.push(song._id); total += song.duration; }
    if (!chosen.length) return res.status(404).json({ message: 'No songs of this genre fit the selected duration.' });
    const name = `Smart-${genre}-${maxMinutes}m`;
    const playlist = await Playlist.findOneAndUpdate({ name }, { name, songs: chosen }, { upsert: true, new: true, setDefaultsOnInsert: true }).populate(populate);
    res.status(201).json(playlist);
  } catch (e) { next(e); }
});
router.post('/playlists/remove-duplicates', async (_req, res, next) => {
  try {
    const lists = await Playlist.find(); let removed = 0;
    for (const p of lists) { const unique = [...new Set(p.songs.map(String))]; removed += p.songs.length - unique.length; p.songs = unique; await p.save(); }
    res.json({ removed, message: `${removed} duplicate playlist entries removed.` });
  } catch (e) { next(e); }
});
router.get('/analytics', async (_req, res, next) => {
  try {
    const [songs, playlists] = await Promise.all([Song.find(), Playlist.find()]);
    const totalSeconds = songs.reduce((n, s) => n + s.duration, 0);
    const totalPlays = songs.reduce((n, s) => n + s.playCount, 0);
    res.json({ totalSongs: songs.length, totalPlaylists: playlists.length, totalPlays, totalSeconds, mostPlayed: [...songs].sort((a,b) => b.playCount-a.playCount || a.title.localeCompare(b.title)).slice(0,8) });
  } catch (e) { next(e); }
});
export default router;
