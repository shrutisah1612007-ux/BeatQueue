import 'dotenv/config';
import mongoose from 'mongoose';
import Song from './models/Song.js';
import Playlist from './models/Playlist.js';
const songs = [
  ['S02','Believer','Imagine Dragons','Rock',204,8],
  ['S03','Levitating','Dua Lipa','Pop',203,11],
  ['S04','Numb','Linkin Park','Rock',187,9],
  ['S05','Shape of You','Ed Sheeran','Pop',233,6],
  ['S06','Starboy','The Weeknd','Pop',230,6],
  ['S08','Kesariya','Arijit Singh','Bollywood',268,10],
  ['101','tum hi ho','arjit singh','bollywood',50,0],
  ['S07','Kesariya','arjit singh','pop',20,0]
];
try {
  await mongoose.connect(process.env.MONGO_URI || 'mongodb://127.0.0.1:27017/beatqueue');
  await Song.deleteMany({}); await Playlist.deleteMany({});
  const inserted = await Song.insertMany(songs.map(([songId,title,artist,genre,duration,playCount]) => ({songId,title,artist,genre,duration,playCount})));
  const byId = Object.fromEntries(inserted.map(s => [s.songId,s._id]));
  await Playlist.insertMany([
    { name: 'Pop Hits', songs: ['S03','S06'].map(id => byId[id]) },
    { name: 'pop', songs: [] },
    { name: 'Smart-bollywood-10m', songs: ['S08','101'].map(id => byId[id]) },
    { name: 'Smart-bollywood-1m', songs: ['101'].map(id => byId[id]) }
  ]);
  console.log('BeatQueue sample songs and playlists imported.');
} catch (e) { console.error(e); process.exitCode = 1; }
finally { await mongoose.disconnect(); }
