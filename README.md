# BeatQueue — Playlist & Smart Shuffle Engine

A full-stack React + Express + MongoDB web application based on the features in the original `BeatQueue.java` console project and the supplied CSV sample data.

## Features
- Song library: add, search, delete
- Playlists: create, delete, add/remove songs
- Player queue: play, pause/resume UI, next and previous
- Smart shuffle: randomized unique tracks, with no repeats until the cycle finishes
- Smart playlist: choose a genre and maximum duration; most-played matching tracks are selected first
- Analytics: library totals, total duration, play counts and most-played leaderboard
- Remove duplicate entries within playlists
- Responsive dark music dashboard

## Requirements
- Node.js and npm
- MongoDB running locally (default: `mongodb://127.0.0.1:27017/beatqueue`)

## Run the backend
1. Open a terminal in the `backend` folder.
2. Run `npm install`.
3. Copy `.env.example` to `.env` (the defaults work with local MongoDB).
4. Make sure MongoDB is running.
5. Run `npm run seed` once to import the supplied sample songs/playlists.
6. Run `npm run dev`.

Backend API: `http://localhost:5000/api/health`

## Run the frontend
1. Open a second terminal in the `frontend` folder.
2. Run `npm install`.
3. Run `npm run dev`.
4. Open the Vite URL, usually `http://localhost:5173`.

## Important notes
- The player controls and queue are implemented, and moving to a track updates its play count. This starter does not stream real audio. Add audio files or legal audio URLs and an HTML audio element if audible playback is required.
- MongoDB must be running before starting the backend. If you already have MongoDB running for another project, this app uses a separate database named `beatqueue`.
- The seed script clears the BeatQueue `songs` and `playlists` collections before importing the supplied sample data. Run it only when you want to reset the sample database.
