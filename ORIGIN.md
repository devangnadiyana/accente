# Accentè: statement of origin

| | |
|---|---|
| Author and owner | Devang Nadiyana |
| Work recorded in this repository from | 31 August 2026 |
| Public since | 1 December 2026 |
| Date of this statement | 2 December 2026 |

## The concept

Accentè simulates what it is like to arrive in a particular place and talk with the people who live there, so that a person can rehearse those conversations before going. The learner talks, by typing or by voice, to an AI character who speaks as a local of that place speaks, with its accent, its words and its turns of phrase, in a scene a newcomer meets there, such as a taxi from the station, a hospital ward or a flat viewing. 

Accentè is a working name and may change. This statement applies to the system described here under whatever name it carries.

The system notices what the learner fails to understand and trains exactly that. The aim is that the learner can follow the people who live there from the day they arrive.

The concept is not limited to these cities or to English. It covers any place, accent, dialect or language, and any situation a newcomer will meet there.

## The system as built and published

1. **Characters who belong to a place.** Each character has a script that fixes who they are, where they are from, the scene the learner meets them in and how they speak. The 5 characters so far are from Glasgow, Edinburgh, Newcastle, Birmingham and London.
2. **An atlas of the accent of each place.** Each entry describes a feature of local speech that a newcomer is likely to miss. Glasgow and Newcastle have an atlas so far, with 96 features between them.
3. **Detection of the moment the learner fails to follow.** When the learner asks for a repeat, for example by saying "sorry?", the system records the line that was not understood.
4. **Diagnosis.** The system matches the missed line against the atlas and works out which features of the accent were in it.
5. **A course and not a chat.** Every observation is kept for each learner. From them the system works out the learner's weak spots, and it briefs the character to bring those features back in later conversations and to introduce what comes next.
6. **A difficulty setting that moves with the learner.** If the learner asks for a repeat 4 or more times in the last 10 turns, the character becomes easier to follow. After 10 turns with at most 1 request, it becomes harder.
7. **A listening check for a place.** The learner hears 12 sentences written for that place, types back what was said, and is marked word by word.
8. **Speech in both directions.** The learner can speak and the character can answer aloud.
9. **Plain English afterwards.** At the end of a conversation the system restates the character's dialect lines in plain standard English.

## Why this statement is published

1. It records that Devang Nadiyana conceived and built this system, and when.
2. It is a public disclosure. The system has been public since 1 December 2026 and this statement since its own date. From those dates they are prior art, so no other person can validly patent this system or an obvious variation of it.
3. It does not give away any right. All rights stay with the owner under the LICENSE file in this repository, and the owner reserves the right to seek patent, design and trade mark protection himself.

Devang Nadiyana
2 December 2026
