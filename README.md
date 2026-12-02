# Accentè: the backend

Accentè trains a newcomer to understand one British regional accent before they arrive.
This is the server: the part with no screen. A front end (web or phone) talks to it over HTTP.

It does four things:

1. **Conversation.** The learner talks to a local character (typed or spoken). The character answers in dialect.
2. **Diagnosis.** When the learner says "sorry?", the app works out which features of the accent were in the line they missed.
3. **A course, not a chat.** Every observation is kept. From them the app works out each learner's weak spots, and the character is told to bring those back and to introduce what comes next.
4. **A three-minute listening check.** Twelve recorded sentences, typed back, marked word by word. No sign-up needed.

Two cities have an Atlas and a listening check: **Glasgow** and **Newcastle**.

## Run it

You need Java 21. Nothing else: the database is a file and the first run downloads the rest.

```bash
./run.sh offline
```

Offline means no keys and no cost: the character speaks from a short script and the voice is a row of beeps. Everything else is real. Then open:

- http://localhost:8000/api/health
- http://localhost:8000/api/reply?persona=newcastle_johnny&text=Hello
- http://localhost:8000/api/say?text=Hello (it should play beeps)
- http://localhost:8000/api/atlas?city=newcastle

To run with the real services, copy `.env.example` to `.env`, fill in the keys, and run `./run.sh`.
Git ignores `.env`. Never put a key in a file that git tracks.

Run the tests:

```bash
./mvnw test
```

They run offline against a throwaway database in memory. They need no keys and cannot touch real data.

## Settings

All settings are environment variables. Locally they come from `.env`; on a host they are set in its environment settings.

| Variable | What it is | Default |
|---|---|---|
| `ANTHROPIC_API_KEY` | Anthropic key (the AI) | none |
| `ANTHROPIC_MODEL` | which Claude model | `claude-haiku-5-5` |
| `DEEPGRAM_API_KEY` | Deepgram key (speech to text) | none |
| `ELEVENLABS_API_KEY` | ElevenLabs key (text to speech) | none |
| `ELEVENLABS_VOICE_ID` | the voice every character uses | none |
| `ELEVENLABS_VOICE_<PERSONA_ID>` | a different voice for one character, e.g. `ELEVENLABS_VOICE_NEWCASTLE_JOHNNY` | the one above |
| `ACCENTE_OFFLINE` | `true` = stand-ins, no keys, no cost | `false` |
| `ACCENTE_DAILY_CALLS` | most paid calls per day (one spoken turn is three); `0` = no limit | `1500` |
| `ACCENTE_CORS_ORIGINS` | which web addresses may call this API from a browser, comma-separated | `http://localhost:5173` |
| `ADMIN_TOKEN` | password for the stats page; empty = the page does not exist | empty |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | the real database (Postgres) | a file in `./data` |
| `PORT` | the port to listen on | `8000` |

## The API

Everything answers JSON except the two addresses that return sound.

### Reference data (free to call)

| | Address | Answer |
|---|---|---|
| GET | `/api/health` | is the server alive |
| GET | `/api/cities` | `["glasgow","newcastle"]` |
| GET | `/api/personas` | the characters: id, name, city, role, hasAtlas |
| GET | `/api/atlas?city=newcastle` | every feature of that city's accent |

### Conversation

| | Address | Send | Answer |
|---|---|---|---|
| POST | `/api/conversations` | `{"persona":"newcastle_johnny","learner":"…"}` | starts a chat with the character speaking first; one turn |
| POST | `/api/reply` | `{"conversation":"…","persona":"newcastle_johnny","learner":"…","text":"Hello"}` | one turn |
| GET | `/api/reply?text=Hello&persona=…` | the same, from the address bar | one turn |
| POST | `/api/talk` | a form with the recording in a field called `audio`, plus `conversation`, `persona`, `learner` | one turn |
| GET | `/api/say?conversation=ID` | | the character's latest line as sound |
| GET | `/api/say?text=…&persona=…&speed=0.8` | | any line as sound |
| POST | `/api/transcribe` | a form with the recording in `audio` | `{"text":"…"}` |
| GET | `/api/conversations/{id}` | | the whole chat |
| GET | `/api/breakdowns?conversation=ID` | | each "sorry?" with the features that were in the missed line |
| GET | `/api/conversations/{id}/summary` | | the end-of-chat page: counts, what was missed and why, the learner's profile |

There are two ways to start a chat. `POST /api/conversations` has the character greet the learner first, which is how it happens in real life. Or send a first line to `/api/reply` or `/api/talk` with `conversation` left out. Either way the answer carries a `conversationId`; send it back as `conversation` with every later turn. `persona` and `learner` only matter at the start.

One turn looks like this:

```json
{
  "conversationId": "2f1c…",
  "speaker": "Johnny Dogs",
  "you": "Sorry?",
  "reply": "Why aye, I'll have ye there in ten minutes, nee bother.",
  "askedForRepeat": true,
  "missedFeatures": ["gan = go, gannin = going", "\"alreet?\" = hello", "pet, hinny, flower, marra"],
  "audioUrl": "/api/say?conversation=2f1c…"
}
```

A spoken turn from a browser is two requests: POST the recording to `/api/talk`, then play `audioUrl`.

### Learners

| | Address | Send | Answer |
|---|---|---|---|
| POST | `/api/learners` | `{"name":"Asha","city":"newcastle","firstLanguage":"Hindi"}` | the learner, with an `id` |
| GET | `/api/learners/{id}` | | the learner |
| GET | `/api/learners/{id}/profile` | | weak spots, what comes next, the whole course map |
| GET | `/api/learners/{id}/conversations` | | their past chats, newest first |

There are no passwords. The `id` is a long random string; the browser keeps it and sends it back. Having the id is being that learner.

### The listening check

| | Address | Send | Answer |
|---|---|---|---|
| POST | `/api/check/start` | `{"city":"newcastle","learner":"…"}` (`learner` is optional) | a `checkId` and twelve clips to play; each says whether it is a real recording yet |
| GET | `/api/check/clips/{clipId}/audio` | | the sound of one clip |
| POST | `/api/check/{checkId}/answer` | `{"clip":"ncl-03","typed":"are you going to town tonight"}` | the mark, and what was really said |
| GET | `/api/check/{checkId}` | | the result so far, and what to practise |

### The private numbers

`GET /api/admin/stats` with the header `X-Admin-Token: <your ADMIN_TOKEN>`. Checks started and learners per city, conversations, repeats asked for, and how much of today's budget is used.

### When things go wrong

| Status | Meaning |
|---|---|
| 400 | something in the request is missing or wrong; the message says what |
| 404 | no such conversation, learner, check, clip or character |
| 409 | that clip has already been answered |
| 429 | the app has used its paid calls for today |
| 502 | Anthropic, Deepgram or ElevenLabs answered with an error, or could not be reached; the message quotes them |
| 503 | a key is missing |

## How it fits together

```
 browser ──HTTP──▶  api/            the endpoints: one class per group of addresses
                     │
                     ▼
                 conversation/      ConversationService.takeTurn: the six steps of one turn
                     │
     ┌───────────────┼──────────────────┬────────────────────┐
     ▼               ▼                  ▼                    ▼
  repair/          atlas/            persona/             learner/
  did they say     which features    brief the character  the evidence ledger,
  "sorry?"         were in the line  for THIS learner     the profile, the difficulty dial
                                        │
                                        ▼
                                      llm/    ChatModel ──▶ AnthropicChat (real) or ScriptedChat (offline)

  voice/   Voice ──▶ ElevenLabsVoice or ToneVoice        Transcriber ──▶ DeepgramTranscriber or ScriptedTranscriber
  check/   the listening check: clips, scorer, results
  config/  ProviderConfig picks real or offline; Budget caps the daily spend; WebConfig lets a browser in
  data/    AllOrNothing: several database writes that succeed or fail together
  text/    Words: one way of cutting a sentence into words, used by everything that compares text
```

## The data files

The accent knowledge is not in Java. It is in text files you can edit:

| File | What it holds |
|---|---|
| `src/main/resources/atlas/<city>.txt` | the features of the accent, one per line |
| `src/main/resources/clips/<city>.txt` | the twelve listening-check sentences; also the recording script |
| `src/main/resources/recordings/<city>/<clip id>.mp3` | the recordings, once they exist |
| `src/main/resources/Sorry.txt` | every way of asking for a repeat |

Each file explains its own format at the top. A mistake in one stops the app at start-up and names the file and line.

**Both Atlases and both clip sets are drafts.** They were written from general knowledge and have not been checked by anyone from Glasgow or Newcastle. A local speaker must read every line before learners rely on them. The recordings do not exist yet; until they do, the check plays the sentence in the stand-in voice.

To add a city: write `atlas/<city>.txt` and `clips/<city>.txt`, add the city's name to `CITIES` in `AtlasLoader`, and add a character in `PersonaLoader`.

## Deploying

The `Dockerfile` builds an image any container host can run. On the host:

1. Create a Postgres database and set `SPRING_DATASOURCE_URL` (in the form `jdbc:postgresql://HOST:5432/DATABASE`), `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. Without them the app writes to a file inside the container, which is wiped on every deploy.
2. Set the three keys, `ELEVENLABS_VOICE_ID`, `ADMIN_TOKEN`, and `ACCENTE_CORS_ORIGINS` (the address of the front end).
3. Set a monthly spending limit on each provider's own website. `ACCENTE_DAILY_CALLS` is a backstop, not the ceiling.

Browsers only allow the microphone on `https://` pages (and on localhost). The host provides HTTPS; nothing in this code has to change for it.

## What is not built

- Streaming: the reply arrives whole, not word by word, so a spoken turn has a pause of a few seconds.
- Cloned local voices. Every character uses a stock ElevenLabs voice.
- Accounts, passwords, email. A learner is a saved id.
- A limit per person. The daily budget is shared by everyone.
- "Delete my data". Until it exists, delete a learner's rows by hand when asked.
- Payments, a dashboard, the phone app, pronunciation scoring.
- Database migrations. Tables are created and extended automatically from the Java classes (`ddl-auto=update`), which never renames or removes a column.

## Copyright and ownership

© 2026 Devang Nadiyana. All rights reserved worldwide. Accentè is proprietary and is not open source. Nothing here may be copied, used, adapted or built on without my written permission. See LICENSE.md for the terms and ORIGIN.md for the record of who created Accentè and when.
