package uk.accente.commoImperium.repair;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

import static java.awt.SystemColor.text;

@Service
public class RepairDetector {
    private final Set<String> phrases = new HashSet<>();

    public RepairDetector() throws IOException{
        ClassPathResource file = new ClassPathResource("Sorry.txt");//file
        try(var reader = new BufferedReader(new InputStreamReader(file.getInputStream()))){
            String line;
            while((line = reader.readLine()) != null){
                if(!line.isBlank()){
                    phrases.add(line.toLowerCase().trim());
                }
            }
        }
    }

    public boolean isRepair(String text) {
        String clean = text.toLowerCase().trim();


        if (phrases.contains(clean)) return true;

        return false;

    }}
/*
# ---------- bare openers ----------
sorry
sorry?
pardon
pardon?
pardon me
pardon me?
i beg your pardon
beg your pardon
beg pardon
begging your pardon
i beg pardon
excuse me?
excuse me, what
excuse me what
scuse me?
what?
what??
eh?
eh??
huh?
huh??
hu?
hm?
hmm?
hmmm?
mm?
mmm?
come again
come again?
say again
say again?
say what
say what?
you what
you what?
do what
do what?
what's that?
whats that?
what was that
what was that?
what's that then
whats that then
what was that then
what's 'at
wossat
wassat
what did you say
what did you just say
what did u say
what u say
what you say
what you said
what did you said
what was that you said
what did you say again
what was that again
what was it again
what did you call it
what did you call that
what do you call it
what do you call that
what's that called
whats that called
what was that called
what'd you say
whatd you say
what'd ya say
whatcha say
whatchu say
what chu say
wotcha say
what ya say
what ya said
wha ya say
you said what
u said what
u said wat

# ---------- regional / colloquial ----------
you wot
you wha
u what
u wot
u wha
ya what
ya wha
yer what
yer wha
yous what
youse what
yous wha
you what mate
you what pal
you what pet
you what love
you what hen
you wot mate
do wha
whit
whit?
whit was that
whit did ye say
whit ye sayin
whit ye on aboot
whit's that
whits that
fit?
fit did ye say
fit ye on aboot
fit's that
hey?
hey??
what pet
what love
what hen
what bab
what pal
what mate
what hinny
what marra
what guv
what darlin
eh pet
eh love
eh hen
eh bab
eh pal
eh mate
eh hinny
eh marra
say again pet
say again love
say again hen
say again pal
say again mate
say again hinny
come again pet
come again love
come again hen
come again pal
come again mate
come again guv
pardon pet
pardon love
pardon hen
pardon pal
pardon mate
wot's that
wots that
wot you say
wot did you say
wot you on about
wot ya on about
wot d'you mean
wot you mean
what's that when it's at home
whats that when its at home
what are you on about
what you on about
what ya on about
what are you talking about
what you talking about
what you chatting
what you chatting about
what are you saying
what you saying
what ya saying
what are you sayin
what you sayin
what are you going on about
what you going on about

# ---------- text-speak / typos ----------
wat?
wut?
wot?
wht?
whut?
wa?
srry
sry
sry?
srry?
??
wdym
wym
wym?
wdym?
idk what you mean
idk what u mean
idk what that means
idk what you said
idk what u said
idk what you're saying
idgi
wat u mean
wat you mean
wat u said
wat you said
wat did u say
wat did you say
wat is that
wats that
wat does that mean
wut u mean
wut you mean
wut did u say
wut did you say
wut is that
wuts that
wut does that mean
wht u mean
wht did u say
wht did you say
wht is that
whts that
wht does that mean
say wat
say wut
say wht
pls repeat
plz repeat
repeat pls
repeat plz
rpt
rpt pls
again pls
again plz
1 more time
1 more
one mo time
one mo

# ---------- asking to repeat ----------
say that again
say that again please
say that again pls
say it again
say it again please
say once more
say that once more
say it once more
say once again
say that once again
say it once again
say again please
please say again
please say that again
please say it again
please say once more
please say one more time
can you say that again
can you say it again
can you say again
can u say that again
could you say that again
could you say it again
could you say again
would you say that again
would you say it again
will you say that again
would you mind saying that again
would you mind saying it again
do you mind saying that again
mind saying that again
repeat that
repeat it
repeat please
repeat that please
repeat it please
repeat that for me
repeat it for me
repeat for me
repeat once
repeat once more
repeat again
repeat that again
please repeat
please repeat that
please repeat it
please repeat once
please repeat once more
can you repeat
can you repeat that
can you repeat it
can you repeat please
can you repeat that please
can u repeat
can u repeat that
could you repeat
could you repeat that
could you repeat it
could you repeat please
could you repeat that please
could u repeat
would you repeat
would you repeat that
would you repeat it
will you repeat
will you repeat that
would you mind repeating
would you mind repeating that
would you mind repeating it
do you mind repeating
do you mind repeating that
mind repeating
mind repeating that
kindly repeat
kindly repeat that
kindly say again
kindly say that again
i need you to repeat
need you to repeat
i need that again
need that again
i need to hear that again
need to hear that again
i need that one more time
one more time
one more time please
one more time pls
once more
once more please
once again
once again please
again?
again please
one more
one more please
one time more
again once
again just once
just once more
just one more time
go again
go on again
run that by me again
run that past me again
run it by me again
run it past me again
run that by me
run that past me
run it by me
go over that again
go through that again
can you go over that again
could you go over that again
can you go through that again
could you go through that again
go over it again
go through it again
back up a sec
back up a second
rewind
can you rewind
rewind that
go back a bit
go back a second
go back a sec
can you go back
could you go back
start again
start over
begin again
from the beginning
from the start
from the top
the whole thing again
all of it again
all that again
everything again
tell me again
tell me that again
tell me again please
can you tell me again
could you tell me again
tell me one more time
tell me once more

# ---------- repeat a specific part ----------
the last part
the last bit
the last word
the last sentence
the first part
the first bit
the first word
the middle bit
the middle part
the end bit
the last part again
the last bit again
the last word again
the first part again
the first bit again
say the last part
say the last bit
say the last word
say the first part
say the first bit
repeat the last part
repeat the last bit
repeat the last word
repeat the first part
repeat the first bit
what was the last part
what was the last bit
what was the last word
what was the first part
what was the first bit
the bit about
the part about
the bit where
the part where
the bit with
the part with
the bit after
the part after
the bit before
the part before
the word after
the word before
after you said
before you said
when you said
what you said about
what you said before
what you said earlier
what you said just now
what you said just there
what was that just then
what was that just there
what was that thing
that thing you said
the thing you said
what you mentioned
what was that word
what's that word
whats that word
what was the word
what word
which word
what word was that
which word was that
what word did you say
which word did you say
the word you said
the word you used
that word you used
that word you said
what was that you called it
what did you call

# ---------- didn't catch / didn't hear ----------
i didn't catch that
i didnt catch that
didn't catch that
didnt catch that
didn't catch
didnt catch
didn't catch it
didnt catch it
didn't catch you
didnt catch you
i didn't quite catch
i didnt quite catch
didn't quite catch
didnt quite catch
i did not catch
did not catch
i couldn't catch
i couldnt catch
couldn't catch
couldnt catch
could not catch
can't catch
cant catch
i can't catch
i cant catch
i didn't get that
i didnt get that
didn't get that
didnt get that
didn't get it
didnt get it
didn't get you
didnt get you
didn't get any of that
didnt get any of that
i did not get
did not get
i didn't hear
i didnt hear
didn't hear
didnt hear
didn't hear that
didnt hear that
didn't hear you
didnt hear you
didn't hear it
didnt hear it
didn't hear the
didnt hear the
i did not hear
did not hear
i couldn't hear
i couldnt hear
couldn't hear
couldnt hear
couldn't hear you
couldnt hear you
couldn't hear that
couldnt hear that
could not hear
i can't hear
i cant hear
can't hear
cant hear
can't hear you
cant hear you
cannot hear
i cannot hear
i missed that
missed that
i missed it
missed it
i missed the
missed the
i missed what you said
missed what you said
i missed the last
missed the last
i missed the first
missed the first
i missed a bit
missed a bit
i missed some of that
missed some of that
i missed most of that
missed most of that
i missed half of that
missed half of that
i missed all of that
missed all of that
hard to hear
it's hard to hear
its hard to hear
hard to hear you
difficult to hear
it's difficult to hear
difficult to hear you
i can barely hear
barely hear
can barely hear
can hardly hear
hardly hear
i can hardly hear
hardly heard
i hardly heard
barely heard
i barely heard
you're breaking up
youre breaking up
breaking up
you broke up
you cut out
cut out
cutting out
you're cutting out
youre cutting out
the line is bad
bad line
bad connection
connection is bad
you're muffled
youre muffled
sounds muffled
too quiet
you're too quiet
youre too quiet
very quiet
you're very quiet
so quiet
too soft
you're too soft
too low
the volume
turn it up
turn up the volume
volume up
i lost the
lost the last
lost the first
lost the end
lost the beginning

# ---------- didn't understand / don't get it ----------
i don't understand
i dont understand
don't understand
dont understand
i didn't understand
i didnt understand
didn't understand
didnt understand
i did not understand
did not understand
i do not understand
do not understand
not understand
i not understand
no understand
i no understand
i can't understand
i cant understand
can't understand
cant understand
i cannot understand
cannot understand
i couldn't understand
i couldnt understand
couldn't understand
couldnt understand
could not understand
i'm not understanding
im not understanding
not understanding
i am not understanding
i am not able to understand
not able to understand
unable to understand
i am unable to understand
hard to understand
it's hard to understand
its hard to understand
difficult to understand
it's difficult to understand
i find it hard to understand
i find it difficult to understand
so hard to understand
so difficult to understand
very hard to understand
very difficult to understand
really hard to understand
really difficult to understand
too hard to understand
too difficult to understand
hard to understand you
difficult to understand you
i understood nothing
understood nothing
i understand nothing
understand nothing
didn't understand a word
didnt understand a word
didn't understand anything
didnt understand anything
didn't understand any of that
didnt understand any of that
didn't understand that
didnt understand that
didn't understand you
didnt understand you
didn't understand it
didnt understand it
didn't understand what you
didnt understand what you
don't understand what you
dont understand what you
don't understand that
dont understand that
don't understand you
dont understand you
don't understand it
dont understand it
don't understand the
dont understand the
not a word
i got nothing
got nothing
got none of that
i got none of that
got nothing from that
i don't get it
i dont get it
don't get it
dont get it
i didn't get it
i didnt get it
i don't get you
i dont get you
don't get you
dont get you
i don't get that
i dont get that
don't get that
dont get that
i'm not getting
im not getting
not getting
not getting it
not getting you
not getting that
i'm not getting it
im not getting it
i'm not getting you
im not getting you
i am not getting
i couldn't get
i couldnt get
i could not get
could not get
i don't follow
i dont follow
don't follow
dont follow
i didn't follow
i didnt follow
didn't follow
didnt follow
i did not follow
did not follow
i do not follow
do not follow
i'm not following
im not following
not following
i am not following
i couldn't follow
i couldnt follow
couldn't follow
couldnt follow
could not follow
i can't follow
i cant follow
can't follow
cant follow
cannot follow
i cannot follow
not able to follow
unable to follow
i am not able to follow
hard to follow
difficult to follow
it's hard to follow
its hard to follow
lost me
you lost me
you've lost me
youve lost me
lost me there
you lost me there
you've lost me there
lost me at
you lost me at
i'm lost
im lost
i am lost
i got lost
i lost you
lost you
lost you there
sorry i lost
i lost the thread
lost the thread
i'm confused
im confused
i am confused
i got confused
i get confused
that's confusing
thats confusing
that is confusing
that confused me
you confused me
you've confused me
youve confused me
now i'm confused
now im confused
i'm not with you
im not with you
not with you
i am not with you
i'm not sure i understand
im not sure i understand
not sure i understand
i'm not sure i understood
not sure i understood
i'm not sure i follow
im not sure i follow
not sure i follow
i'm not sure i got that
not sure i got that
i'm not sure i get it
not sure i get it
i'm not sure i heard
not sure i heard
i'm not sure i caught
not sure i caught
i'm not sure what you mean
im not sure what you mean
not sure what you mean
i'm not sure what that means
not sure what that means
i'm not sure what you said
im not sure what you said
not sure what you said
i'm not sure what you
not sure what you
i'm not sure what that
not sure what that
i don't know what you mean
i dont know what you mean
don't know what you mean
dont know what you mean
i don't know what that means
i dont know what that means
don't know what that means
dont know what that means
i don't know what you said
i dont know what you said
don't know what you said
dont know what you said
i don't know what you're saying
i dont know what youre saying
don't know what you're saying
dont know what youre saying
i don't know what you
i dont know what you
no idea what you mean
no idea what that means
no idea what you said
no idea what you're saying
no idea what youre saying
no idea what you
no idea what that
i have no idea what
i've no idea what
ive no idea what
not a clue what
no clue what
i have no clue what
i've no clue what
haven't a clue what
havent a clue what
that went over my head
over my head
went over my head
way over my head
straight over my head
that's beyond me
thats beyond me
beyond me
that's lost on me
thats lost on me
lost on me
doesn't make sense
doesnt make sense
does not make sense
makes no sense
make no sense
made no sense
that made no sense
that makes no sense
i can't make sense
i cant make sense
can't make sense of
cant make sense of
couldn't make sense
couldnt make sense
not making sense
that's not making sense
you're not making sense
youre not making sense
i can't make head nor tail
cant make head nor tail
head nor tail
i can't make heads or tails
cant make heads or tails
heads or tails of
double dutch
it's all greek to me
all greek to me
greek to me
gibberish
that's gibberish
sounds like gibberish
gobbledygook
mumbo jumbo

# ---------- meaning / word queries ----------
what do you mean
what you mean
what d'you mean
whatdya mean
what'd you mean
what'd ya mean
whatcha mean
whatchu mean
what do you mean by
what you mean by
what did you mean
what did you mean by
what does that mean
what does it mean
what does this mean
what's that mean
whats that mean
what that means
what it means
what this means
what does that word mean
what does this word mean
what does the word mean
what's that word mean
whats that word mean
what does that phrase mean
what's that phrase mean
what does that expression mean
what is meaning
what is the meaning
what's the meaning
whats the meaning
the meaning of that
the meaning of this
the meaning of that word
the meaning of the word
meaning of that
meaning of this
meaning of that word
meaning of the word
meaning?
meaning??
what is that word
what's that word
whats that word
what was that word
what is this word
what's this word
whats this word
what is the word
what's the word
whats the word
i don't know this word
i dont know this word
i don't know that word
i dont know that word
don't know this word
dont know this word
don't know that word
dont know that word
do not know this word
do not know that word
i do not know this word
i do not know that word
this word i don't know
this word i dont know
that word i don't know
that word i dont know
new word for me
that's a new word
thats a new word
new word
never heard that word
never heard that before
never heard of that
never heard of it
never heard that one
never heard of that word
haven't heard that
havent heard that
haven't heard that before
havent heard that before
haven't heard of that
havent heard of that
haven't heard that word
havent heard that word
first time hearing
first time i hear
first time i've heard
first time ive heard
first time i heard
i've never heard
ive never heard
never heard
not heard that
not heard of that
not heard that before
not heard that word
define that
define it
can you define
could you define
define that word
define the word
what's the definition
whats the definition
what is the definition
the definition of
definition of
definition?
is that a word
is that even a word
is that english
is that a real word
what language is that
what kind of word is that
is that slang
is that a slang
is that scottish
is that geordie
is that a scottish word
is that a geordie word
is that a local word
is that a local thing
is that a northern thing
is that a scottish thing
is that a glasgow thing
is that a newcastle thing
is that a birmingham thing
is that a london thing
is that a brummie thing
is that a cockney thing
is that dialect
is that a dialect word

# ---------- confirmation checks ----------
did you say
did you just say
did u say
did u just say
did you say that
did you mean
did you mean that
do you mean
d'you mean
you mean
u mean
so you mean
so you're saying
so youre saying
so you are saying
so you said
you're saying
youre saying
are you saying
are you telling me
you're telling me
youre telling me
so you're telling me
so youre telling me
is that what you said
is that what you mean
is that what you meant
is that what u said
is that what u mean
was that what you said
was that what you meant
is that right
is that correct
did i hear that right
did i hear right
did i hear you right
did i hear you correctly
did i hear correctly
did i hear that correctly
did i get that right
did i get it right
did i get you right
did i understand right
did i understand you right
did i understand that right
did i understand correctly
did i understand you correctly
did i understand that correctly
did i catch that right
did i catch you right
if i understood
if i understood right
if i understood correctly
if i understood you
if i understand correctly
if i understand right
if i understand you
if i heard right
if i heard correctly
if i heard you right
if i heard you correctly
if i got that right
if i got you right
if i caught that right
let me check i understood
let me check i heard
let me check i got that
let me check i understand
let me make sure i heard
let me make sure i understood
let me make sure i got that
let me make sure i understand
make sure i heard
make sure i understood
make sure i got that
make sure i understand
just to make sure i heard
just to make sure i understood
just to check i heard
just to check i understood
just to check i got
just to check i understand
just to be sure i heard
just to be sure i understood
just to be clear, did you
just to be clear did you
so to be clear
sorry did you say
sorry, did you say
sorry you said
sorry, you said
sorry did you mean
sorry, did you mean
sorry do you mean
sorry, do you mean
wait did you say
wait, did you say
wait you said
wait, you said
wait did you mean
wait, did you mean
hold on did you say
hang on did you say
hang on, did you say
hold on, did you say
hang on you said
hold on you said
you said what?
you said what now
what now?
what now
say that one more time, did you say
did you say that or

# ---------- slow down ----------
slow down
slow down please
slow down pls
please slow down
slow down a bit
slow down a little
slow down for me
can you slow down
could you slow down
would you slow down
can u slow down
slow please
please slow
slower
slower please
please slower
a bit slower
bit slower
a little slower
little slower
much slower
slower for me
more slowly
more slowly please
a bit more slowly
a little more slowly
slowly please
please slowly
speak slow
speak slowly
speak slower
speak more slowly
speak slow please
speak slowly please
speak slower please
please speak slow
please speak slowly
please speak slower
please speak more slowly
can you speak slower
can you speak slowly
can you speak slow
can you speak more slowly
could you speak slower
could you speak slowly
could you speak slow
could you speak more slowly
would you speak slower
would you speak more slowly
can u speak slower
can u speak slowly
talk slow
talk slowly
talk slower
talk more slowly
talk slow please
talk slowly please
talk slower please
please talk slow
please talk slowly
please talk slower
can you talk slower
can you talk slowly
can you talk slow
can you talk more slowly
could you talk slower
could you talk slowly
could you talk more slowly
say it slowly
say it slower
say it slow
say it more slowly
say that slowly
say that slower
say that slow
say that more slowly
say slowly
say slower
say slow
say it again slowly
say it again slower
say that again slowly
say that again slower
repeat slowly
repeat slower
repeat that slowly
repeat that slower
repeat it slowly
repeat it slower
once more slowly
one more time slowly
one more time slower
once more slower
again slowly
again slower
again but slower
again but slowly
again, slowly
again, slower
that was too fast
that was too quick
that's too fast
thats too fast
that is too fast
that's too quick
thats too quick
you're too fast
youre too fast
you are too fast
you're too quick
youre too quick
you're going too fast
youre going too fast
you're talking too fast
youre talking too fast
you're speaking too fast
youre speaking too fast
you talk too fast
you speak too fast
you talk very fast
you speak very fast
you talk so fast
you speak so fast
you are speaking fast
you are speaking too fast
you are talking too fast
you're speaking very fast
youre speaking very fast
speaking too fast
talking too fast
too fast for me
too quick for me
that was fast
that was quick
that was a bit fast
that was a bit quick
bit fast
bit quick
a bit fast
a bit quick
bit fast that
bit quick that
too fast, sorry
too fast sorry
not so fast
not that fast
not so quick
take it slow
take it slower
take it slowly
take it easy
go slow
go slower
go slowly
go easy
go a bit slower
go a little slower
ease up
ease off
can't keep up
cant keep up
i can't keep up
i cant keep up
couldn't keep up
couldnt keep up
i couldn't keep up
not keeping up
i'm not keeping up
im not keeping up
can't catch up
cant catch up
hard to keep up
difficult to keep up
you lost me, too fast
you lost me too fast

# ---------- speak up / clearer ----------
speak up
speak up please
speak up a bit
can you speak up
could you speak up
would you speak up
speak louder
speak louder please
louder
louder please
a bit louder
bit louder
a little louder
little louder
can you be louder
could you be louder
can you speak louder
could you speak louder
can you talk louder
could you talk louder
say it louder
say that louder
speak clearly
speak clear
speak clearly please
speak more clearly
more clearly
more clearly please
clearly please
can you speak clearly
could you speak clearly
can you speak more clearly
could you speak more clearly
would you speak more clearly
say it clearly
say it clear
say that clearly
say clearly
say it more clearly
say that more clearly
clearer please
a bit clearer
bit clearer
a little clearer
be clearer
can you be clearer
could you be clearer
can you be a bit clearer
could you be a bit clearer
that's not clear
thats not clear
that is not clear
that wasn't clear
that wasnt clear
that was not clear
that's unclear
thats unclear
that is unclear
it's unclear
its unclear
not very clear
that's not very clear
thats not very clear
not so clear
i'm not clear
im not clear
i am not clear
i'm not clear on
im not clear on
not clear on
not clear what you
not clear what that
i'm unclear
im unclear
i am unclear
unclear on
unclear what you
unclear what that
you're mumbling
youre mumbling
mumbling
you mumbled
don't mumble
dont mumble
stop mumbling
you're muttering
muttering
enunciate
articulate
pronounce that
pronounce it
pronounce that again
pronounce it again
pronounce that for me
pronounce it for me
how do you pronounce
how do you pronounce that
how do you pronounce it
how is it pronounced
how is that pronounced
how's that pronounced
hows that pronounced
how's it pronounced
hows it pronounced
pronunciation
the pronunciation
your pronunciation
say it properly
say that properly
speak properly
talk properly
say it right
say it correctly
say it clearly for me

# ---------- rephrase / simpler / plain ----------
rephrase
rephrase that
rephrase it
rephrase please
rephrase that please
can you rephrase
could you rephrase
would you rephrase
please rephrase
can you rephrase that
could you rephrase that
can u rephrase
reword
reword that
reword it
can you reword
could you reword
put that another way
put it another way
put that a different way
put it a different way
put that differently
put it differently
put that in other words
put it in other words
say it another way
say that another way
say it a different way
say that a different way
say it differently
say that differently
say it in other words
say that in other words
another way
another way please
a different way
different way
in another way
in a different way
in other words
in different words
other words
different words
use other words
use different words
use simpler words
use simple words
use easier words
use easy words
use plain words
simpler words
simple words
easier words
easy words
plain words
in simple words
in simpler words
in easy words
in easier words
in plain words
simple words please
simpler words please
easy words please
easier words please
plain words please
simply please
say it simply
say that simply
say simply
say simple
say it simple
say that simple
say simple please
say it simple please
keep it simple
make it simple
make it simpler
make it easy
make it easier
make that simpler
make that easier
simpler please
easier please
simpler
easier
more simple
more simply
more easy
simplify
simplify that
can you simplify
could you simplify
dumb it down
dumb that down
break it down
break that down
break it down for me
break that down for me
can you break that down
could you break that down
can you break it down
could you break it down
walk me through
walk me through that
walk me through it
take me through that
take me through it
step by step
one step at a time
one thing at a time
one at a time
in english please
english please
say it in english
say that in english
can you say that in english
could you say that in english
can you say it in english
could you say it in english
in plain english
plain english
plain english please
in plain english please
in proper english
proper english
proper english please
in normal english
normal english
normal english please
in standard english
standard english
in simple english
simple english
simple english please
in easy english
easy english
easy english please
in clear english
clear english
in real english
in actual english
in queen's english
in the queen's english
in king's english
in the king's english
bbc english
in bbc english
speak english
speak english please
english, please
just english
in english, please
no slang
no slang please
without slang
without the slang
less slang
without the accent
without accent
without the dialect
without dialect
no accent
no accent please
less accent
with less accent
drop the accent
lose the accent
tone down the accent
ease off the accent
normal accent
in a normal accent
your normal voice
normal voice
in your normal voice
in a normal voice
not so scottish
not so geordie
not so brummie
not so cockney
less scottish
less geordie
less brummie
less cockney
less glaswegian

# ---------- explain / clarify / spell ----------
explain that
explain it
explain please
explain that please
explain it please
explain again
explain that again
explain it again
explain what you mean
explain what that means
explain what you said
explain that word
explain the word
explain that phrase
explain the phrase
explain that to me
explain it to me
explain to me
can you explain
could you explain
would you explain
please explain
can you explain that
could you explain that
can you explain it
could you explain it
can you explain please
could you explain please
can you explain that word
could you explain that word
can you explain the word
could you explain the word
can you explain what you mean
could you explain what you mean
can you explain what that means
could you explain what that means
can u explain
can u explain that
i need you to explain
need you to explain
i need an explanation
need an explanation
explanation please
can you clarify
could you clarify
would you clarify
please clarify
clarify that
clarify it
clarify please
clarify that please
clarify what you mean
clarify what that means
clarify what you said
clarify for me
clarify that for me
can you clarify that
could you clarify that
can you clarify what you mean
could you clarify what you mean
i need clarification
need clarification
clarification please
some clarification
elaborate
elaborate please
elaborate on that
can you elaborate
could you elaborate
would you elaborate
please elaborate
expand on that
can you expand on that
could you expand on that
spell that
spell it
spell that please
spell it please
spell that for me
spell it for me
spell that out
spell it out
spell that word
spell the word
can you spell that
could you spell that
would you spell that
can you spell it
could you spell it
can you spell that word
could you spell that word
can you spell the word
could you spell the word
can u spell that
how do you spell
how do you spell that
how do you spell it
how do you spell that word
how is that spelled
how is that spelt
how's that spelled
hows that spelled
how's that spelt
hows that spelt
how is it spelled
how is it spelt
how's it spelled
how's it spelt
what's the spelling
whats the spelling
the spelling
spelling?
spelling please
write it
write it down
write that down
write that
write it please
write that please
write it for me
write that for me
write it out
write that out
can you write that
could you write that
can you write it
could you write it
can you write that down
could you write that down
can you write it down
could you write it down
type it
type that
type it out
type that out
can you type that
could you type that
can you type it
could you type it
text it
text it to me
text me that
send it in text
put it in writing
in writing
in writing please
show me the word
show me that word
show me how it's written
show me how its written
show me how it's spelt
show me how its spelt

# ---------- accent complaints ----------
hard accent
difficult accent
strong accent
thick accent
heavy accent
your accent is strong
your accent is thick
your accent is heavy
your accent is hard
your accent is difficult
your accent is strong
your accent is very strong
your accent is so strong
your accent is really strong
accent is strong
accent is thick
accent is hard
accent is difficult
accent is very strong
accent is so strong
the accent is hard
the accent is difficult
the accent is strong
the accent is thick
the accent is heavy
the accent is very strong
can't understand your accent
cant understand your accent
can't understand the accent
cant understand the accent
i can't understand your accent
i cant understand your accent
i can't understand the accent
i cant understand the accent
don't understand your accent
dont understand your accent
don't understand the accent
dont understand the accent
i don't understand your accent
i dont understand your accent
i don't understand the accent
i dont understand the accent
couldn't understand your accent
couldnt understand your accent
couldn't understand the accent
couldnt understand the accent
not used to the accent
not used to your accent
not used to this accent
not used to that accent
i'm not used to the accent
im not used to the accent
i'm not used to your accent
im not used to your accent
i am not used to the accent
i am not used to your accent
not used to scottish
not used to geordie
not used to brummie
not used to cockney
not used to glaswegian
not used to the scottish accent
not used to the geordie accent
not used to the brummie accent
not used to the cockney accent
not used to the glasgow accent
new to the accent
new to this accent
new to your accent
i'm new to the accent
im new to the accent
i'm new to this accent
im new to this accent
i am new to the accent
i am new to this accent
difficult to understand your accent
difficult to understand the accent
hard to understand your accent
hard to understand the accent
your accent is hard to understand
your accent is difficult to understand
the accent is hard to understand
the accent is difficult to understand
struggling with the accent
struggling with your accent
struggling with this accent
struggle with the accent
struggle with your accent
i struggle with the accent
i struggle with your accent
i'm struggling with the accent
im struggling with the accent
i'm struggling with your accent
im struggling with your accent
the accent is throwing me
your accent is throwing me
accent is throwing me
the accent throws me
your accent throws me
accent throws me off
the accent is getting me
your accent is getting me
accent is getting me
the accent is a lot
your accent is a lot
that's a strong accent
thats a strong accent
that's a thick accent
thats a thick accent
that's some accent
thats some accent
what an accent
some accent you've got
some accent youve got
never heard that accent
never heard this accent
never heard an accent like
i've never heard that accent
ive never heard that accent
i've never heard this accent
ive never heard this accent
first time hearing this accent
first time hearing that accent
first time hearing a scottish
first time hearing a geordie
first time hearing a brummie
first time hearing a cockney
first time hearing scottish
first time hearing geordie
first time hearing brummie
first time hearing cockney
first time hearing glaswegian
where are you from
where is that accent from
where's that accent from
wheres that accent from
what accent is that
what accent is this
what accent do you have
is that scottish
is that a scottish accent
is that geordie
is that a geordie accent
is that brummie
is that a brummie accent
is that cockney
is that a cockney accent
is that glaswegian
is that a glaswegian accent
is that a glasgow accent
is that an edinburgh accent
is that a newcastle accent
is that a birmingham accent
is that a london accent

# ---------- struggling / difficulty ----------
i'm struggling
im struggling
i am struggling
struggling
struggling here
i'm struggling here
im struggling here
struggling a bit
i'm struggling a bit
im struggling a bit
struggling to understand
struggling to follow
struggling to hear
struggling to catch
struggling to keep up
struggling to get
struggling with this
struggling with that
struggling with you
i struggle to understand
i struggle to follow
i struggle to hear
i struggle to catch
having trouble
having trouble understanding
having trouble following
having trouble hearing
having trouble catching
having trouble with this
having trouble with that
having trouble with you
having trouble with the
trouble understanding
trouble following
trouble hearing
trouble catching
i'm having trouble
im having trouble
i am having trouble
having difficulty
having difficulty understanding
having difficulty following
having difficulty hearing
having difficulty with this
having difficulty with that
having difficulty with the
difficulty understanding
difficulty following
difficulty hearing
i'm having difficulty
im having difficulty
i am having difficulty
having a hard time
having a hard time understanding
having a hard time following
having a hard time hearing
having a hard time with this
having a hard time with that
hard time understanding
hard time following
hard time hearing
i'm having a hard time
im having a hard time
i am having a hard time
it's hard for me
its hard for me
it is hard for me
hard for me
hard for me to understand
hard for me to follow
hard for me to hear
hard for me to catch
it's difficult for me
its difficult for me
it is difficult for me
difficult for me
difficult for me to understand
difficult for me to follow
difficult for me to hear
this is hard to understand
this is difficult to understand
this is hard to follow
this is difficult to follow
this is hard for me
this is difficult for me
that's hard for me
thats hard for me
that's difficult for me
thats difficult for me
too hard for me
too difficult for me
too hard to understand
too difficult to understand
too hard to follow
too difficult to follow
too much for me
that's too much
thats too much
a lot to take in
that's a lot to take in
thats a lot to take in
too much to take in
that's a lot
thats a lot
that was a lot
overwhelmed
i'm overwhelmed
im overwhelmed
i am overwhelmed
overwhelming
that's overwhelming
thats overwhelming
i can't process
i cant process
can't process
cant process
can't process that
cant process that
i can't take that in
i cant take that in
can't take that in
cant take that in
brain can't
my brain can't
my brain cant
brain is not
my brain is not
my brain is fried
brain fried
my head hurts
head hurts
my head is spinning
head is spinning
my head's spinning
head's spinning
i'm dizzy from that
i'm not getting anywhere
im not getting anywhere
not getting anywhere
not getting anything
i'm not getting anything
im not getting anything
getting nothing
i'm getting nothing
im getting nothing
i'm not getting any of this
im not getting any of this
not getting any of this
i'm not getting any of that
im not getting any of that
not getting any of that
losing me
you're losing me
youre losing me
you are losing me
you've lost me completely
youve lost me completely
completely lost
i'm completely lost
im completely lost
totally lost
i'm totally lost
im totally lost
utterly lost
i'm utterly lost
im utterly lost
so lost
i'm so lost
im so lost
very lost
i'm very lost
im very lost
lost, sorry
lost sorry

# ---------- polite / formal ----------
i'm afraid i didn't catch that
im afraid i didnt catch that
i'm afraid i didn't catch
im afraid i didnt catch
i'm afraid i didn't understand
im afraid i didnt understand
i'm afraid i don't understand
im afraid i dont understand
i'm afraid i missed that
im afraid i missed that
i'm afraid i didn't follow
im afraid i didnt follow
i'm afraid i'm not following
im afraid im not following
i'm afraid you've lost me
im afraid youve lost me
i'm afraid i didn't hear
im afraid i didnt hear
i'm afraid i couldn't hear
im afraid i couldnt hear
i'm afraid i didn't get that
im afraid i didnt get that
i'm afraid i'm lost
im afraid im lost
i'm afraid i don't follow
im afraid i dont follow
apologies i didn't catch
apologies i didnt catch
apologies, i didn't catch
apologies i missed that
apologies, i missed that
apologies i didn't understand
apologies i didnt understand
apologies i don't understand
apologies i dont understand
apologies could you repeat
apologies, could you repeat
apologies can you repeat
apologies, can you repeat
apologies could you say that again
apologies can you say that again
apologies, what was that
apologies what was that
apologies, what
apologies what
my apologies i didn't
my apologies i didnt
my apologies, i didn't
my apologies could you
my apologies, could you
my apologies can you
my apologies, can you
my apologies, what
my apologies what
forgive me i didn't
forgive me i didnt
forgive me, i didn't
forgive me i didn't catch
forgive me i didn't understand
forgive me i don't understand
forgive me i missed
forgive me, what
forgive me what
forgive me could you
forgive me, could you
i do apologise, what
i do apologise what
i do apologize, what
i do apologize what
i apologise, what
i apologise what
i apologize, what
i apologize what
i'm so sorry what
im so sorry what
i'm so sorry, what
im so sorry, what
i'm so sorry i didn't
im so sorry i didnt
i'm so sorry i missed
im so sorry i missed
so sorry what
so sorry, what
so sorry i didn't
so sorry i didnt
so sorry i missed
so sorry could you
so sorry, could you
so sorry can you
so sorry, can you
terribly sorry what
terribly sorry, what
terribly sorry i didn't
terribly sorry i didnt
terribly sorry could you
terribly sorry, could you
i'm terribly sorry what
im terribly sorry what
i'm terribly sorry, what
im terribly sorry, what
awfully sorry what
awfully sorry, what
awfully sorry i didn't
awfully sorry could you
dreadfully sorry what
dreadfully sorry, what
ever so sorry what
ever so sorry, what
ever so sorry i didn't
would you be so kind as to repeat
would you be so kind as to say that again
would you be so kind
would you kindly repeat
would you kindly say that again
would you kindly
if you don't mind repeating
if you dont mind repeating
if you wouldn't mind repeating
if you wouldnt mind repeating
if you wouldn't mind saying that again
if you wouldnt mind saying that again
if you wouldn't mind
if you wouldnt mind
if you could repeat
if you could say that again
if you could just repeat
if you could just say that again
i wonder if you could repeat
i wonder if you could say that again
i wonder if you could
i wonder if you'd mind
i wonder if youd mind
i was wondering if you could repeat
i was wondering if you could say that again
might you repeat
might you say that again
might i ask you to repeat
might i ask what you said
might i ask what that means
may i ask you to repeat
may i ask what you said
may i ask what that means
may i ask what you mean
may i ask what that was
could i ask you to repeat
could i ask you to say that again
could i ask what you said
could i ask what that means
could i ask what you mean
could i ask what that was
can i ask you to repeat
can i ask you to say that again
can i ask what you said
can i ask what that means
can i ask what you mean
can i ask what that was
i'd appreciate if you could repeat
id appreciate if you could repeat
i would appreciate if you could repeat
i'd appreciate it if you could repeat
i'd appreciate if you could say that again
i would appreciate if you could say that again
i'd be grateful if you could repeat
id be grateful if you could repeat
i would be grateful if you could repeat
i'd be grateful if you could say that again
i would be grateful if you could say that again
sorry to ask again
sorry to ask again but
sorry to ask you to repeat
sorry to make you repeat
sorry to make you say that again
sorry to keep asking
sorry to keep asking you
sorry for asking again
sorry for asking you to repeat
sorry i keep asking
sorry i have to ask again
sorry, one more time
sorry, once more
sorry, again
sorry, could you
sorry could you
sorry, can you
sorry can you
sorry, would you
sorry would you
excuse me, could you repeat
excuse me could you repeat
excuse me, can you repeat
excuse me can you repeat
excuse me, could you say that again
excuse me could you say that again
excuse me, can you say that again
excuse me can you say that again
excuse me, what was that
excuse me what was that
excuse me, what did you say
excuse me what did you say
excuse me i didn't catch
excuse me i didnt catch
excuse me, i didn't catch
excuse me i didn't understand
excuse me i didnt understand
excuse me, i didn't understand
excuse me i don't understand
excuse me i dont understand
excuse me, i don't understand
excuse me i missed that
excuse me, i missed that

# ---------- non-native learner phrasings ----------
sorry my english
sorry, my english
sorry for my english
sorry about my english
my english is not good
my english is not so good
my english is not very good
my english is bad
my english is poor
my english is weak
my english is not strong
my english is limited
my english not good
my english not so good
english not good
english is not good
i don't speak english well
i dont speak english well
i don't speak english very well
i dont speak english very well
i don't speak good english
i dont speak good english
i don't speak much english
i dont speak much english
i speak little english
i speak a little english
only little english
little english
i am learning english
i'm learning english
im learning english
still learning english
i'm still learning english
im still learning english
i am still learning english
i'm still learning
im still learning
still learning
learning english
english is not my first language
english is not my first
english isn't my first language
english isnt my first language
not my first language
english is my second language
english second language
english is not my native
english is not my mother tongue
not my mother tongue
not my native language
non native speaker
non-native speaker
i'm not a native speaker
im not a native speaker
i am not a native speaker
not a native speaker
i'm not native
im not native
i am not native
not native
i'm not english
im not english
i am not english
i'm not british
im not british
i am not british
i'm not from here
im not from here
i am not from here
not from here
i'm foreign
im foreign
i am foreign
i'm a foreigner
im a foreigner
i am a foreigner
foreigner here
i'm new here
im new here
i am new here
i'm new
im new
i am new
i am new to
i'm new to
im new to
new here
just new here
i just arrived
i've just arrived
ive just arrived
i have just arrived
just arrived
i just came
i just got here
i've just got here
ive just got here
just got here
just landed
i just landed
i've just landed
ive just landed
i just moved here
i've just moved here
ive just moved here
just moved here
i just moved
first week here
my first week
my first day
first day here
it's my first day
its my first day
it's my first week
its my first week
new to the uk
new to uk
new to england
new to scotland
new to britain
new to newcastle
new to glasgow
new to edinburgh
new to birmingham
new to london
new to the country
new in the country
new in the uk
new in england
new in scotland
i am new in uk
i am new in the uk
i am new to uk
i am new to the uk
i'm new to the uk
im new to the uk
i'm new to uk
im new to uk
i am not understanding
i am not able to understand
i am not able to follow
i am not able to hear
i am not able to get
i am not able to catch
i not able to understand
not able to understand you
not able to follow you
not able to hear you
not able to get you
not able to catch
not able understand
not able follow
not able hear
i not understanding
i not follow
i not following
i not get
i not getting
i not hear
i not hearing
i not catch
i am not getting you
i am not getting it
i am not getting this
i am not getting that
i am not following you
i am not following this
i am not following that
please repeat once
please repeat one time
please repeat one more time
please repeat again
please repeat slowly
please repeat that slowly
please repeat it slowly
please say once
please say one time
please say once more
please say one more time
please say again slowly
please say slowly
please say that slowly
please say it slowly
please tell again
please tell once more
please tell one more time
please tell me again
please tell slowly
please tell me slowly
please one more time
please once more
please once again
please one more
please again
please again slowly
please again once
please slow
please slowly
please slow speak
please speak slow
please speak slowly
please slow talk
please talk slow
please talk slowly
speak slow please
speak slowly please
talk slow please
talk slowly please
slow speak please
slowly speak please
slow please
slowly please
little slow please
little slowly please
bit slow please
bit slowly please
kindly repeat
kindly repeat that
kindly repeat once
kindly repeat once more
kindly say again
kindly say that again
kindly say once more
kindly speak slowly
kindly speak slow
kindly explain
kindly explain that
kindly clarify
kindly tell again
kindly tell me again
what you said
what you said?
what you say
what you say?
what did you said
what did you tell
what you tell
what you told
what you are saying
what you are telling
what you were saying
what you mean
what you mean?
what it mean
what it means
what this mean
what this means
what that mean
what that means
what is mean
what is meaning
what is the mean
what is the meaning
what is meaning of
what is the meaning of
what meaning
what meaning of
meaning of this
meaning of that
meaning of this word
meaning of that word
meaning of the word
this meaning
that meaning
meaning of it
its meaning
it's meaning
what is this
what is this?
what is that
what is that?
this is what
that is what
what is that word
what is this word
what is the word
what word is this
what word is that
which word is this
which word is that
what word this
what word that
i don't know this
i dont know this
i don't know that
i dont know that
i do not know this
i do not know that
this i don't know
this i dont know
that i don't know
that i dont know
i don't know what is this
i dont know what is this
i don't know what is that
i dont know what is that
i don't know what this is
i dont know what this is
i don't know what that is
i dont know what that is
i don't know this one
i dont know this one
i don't know that one
i dont know that one
don't know this one
dont know this one
don't know that one
dont know that one
not know this
not know that
not know this word
not know that word
i not know this
i not know that
i not know this word
i not know that word
i no know
i no know this
i no know that
no know this
no know that
sorry i don't know
sorry i dont know
sorry, i don't know
sorry i don't know this
sorry i dont know this
sorry i don't know that
sorry i dont know that
sorry i don't know this word
sorry i dont know this word
sorry i don't know that word
sorry i dont know that word
sorry i don't understand
sorry i dont understand
sorry, i don't understand
sorry i didn't understand
sorry i didnt understand
sorry, i didn't understand
sorry i not understand
sorry i no understand
sorry no understand
sorry not understand
sorry i can't understand
sorry i cant understand
sorry, i can't understand
sorry i couldn't understand
sorry i couldnt understand
sorry i don't get
sorry i dont get
sorry i didn't get
sorry i didnt get
sorry i not get
sorry i don't follow
sorry i dont follow
sorry i didn't follow
sorry i didnt follow
sorry i not follow
sorry i can't hear
sorry i cant hear
sorry i couldn't hear
sorry i couldnt hear
sorry i didn't hear
sorry i didnt hear
sorry i not hear
sorry i missed
sorry i missed that
sorry i missed it
sorry i'm lost
sorry im lost
sorry i lost
sorry i am lost
sorry i'm confused
sorry im confused
sorry i am confused
sorry i'm new
sorry im new
sorry i am new
sorry i'm new here
sorry im new here
sorry i am new here
sorry i just arrived
sorry i just came
sorry i'm foreign
sorry im foreign
sorry i am foreign
sorry my accent
sorry for my accent
sorry about my accent
excuse me i don't know
excuse me i dont know
excuse me, i don't know
excuse me i not understand
excuse me i no understand
excuse me what is this
excuse me what is that
excuse me what mean
excuse me what meaning
excuse me what you said
excuse me what you say
excuse me, what you said
excuse me, what you say
excuse me please repeat
excuse me, please repeat
excuse me please say again
excuse me, please say again
excuse me please slowly
excuse me, please slowly
this word i don't know
this word i dont know
this word i not know
this word i no know
this word what
this word what mean
this word what meaning
this word meaning
this word means
that word i don't know
that word i dont know
that word i not know
that word what
that word what mean
that word meaning
that word means
the word you said i don't know
the word you said i dont know
can you explain please
could you explain please
can you explain me
could you explain me
explain me
explain me please
explain me this
explain me that
explain me this word
explain me that word
can you explain this word
can you explain that word
can you explain the word
please explain this
please explain that
please explain this word
please explain that word
please explain the word
please explain me
please explain me this
please explain me that
please explain again
please explain once more
please explain one more time
what is this word
what is this word?
what is this word mean
what is that word mean
what is the word mean
what does this word means
what does that word means
what does it means
what does that means
what does this means
what is it means
what is that means
what is this means
i want to understand
i want to know
i want to know what
i want to know meaning
i want to know the meaning
i want to know what you said
i want to know what you mean
i want to know what that means
i want to know what this means
i want to know what is this
i want to know what is that
i want to know this word
i want to know that word
i need to understand
i need to know
i need to know what
i need to know what you said
i need to know what you mean
i need to know what that means
i need to know what this means
i need to know this word
i need to know that word
help me understand
help me to understand
help me understand this
help me understand that
help me understand what you
help me understand what that
please help me understand
please help me to understand
can you help me understand
could you help me understand
i need help understanding
i need help to understand
need help understanding
need help to understand
help me with this word
help me with that word
help me with the word
help with this word
help with that word
help with the word
teach me this word
teach me that word
teach me the word
teach me this
teach me that
teach me what that means
teach me what this means
teach me what you said
teach me how to say
teach me how you say
how you say
how you say that
how you say this
how do you say
how do you say that
how do you say this
how do you say it
how to say
how to say that
how to say this
how to say it
how is it said
how's it said
hows it said
how do you say in english
how do you say that in english
how do you say this in english
how to say in english
how to say that in english
how to say this in english
how you say in english
in english how
in english what
in english what is
in english what is that
in english what is this
in english what you said
in english please what
in your language
in your english
your english
your english is
your english is different
your english is hard
your english is difficult
your english is strange
your english different
your english hard
your english difficult
different english
strange english
you speak different
you speak differently
you speak strange
you speak strangely
you talk different
you talk differently
you talk strange
you talk strangely
you say different
you say it different
you say it differently
you say that different
you say that differently
you say words different
you say words differently
you pronounce different
you pronounce differently
you pronounce it different
you pronounce it differently
you pronounce that different
you pronounce that differently
you speak too different
you speak very different
you speak so different
you talk too different
you talk very different
you talk so different
you speak not like
you speak not like the
you don't speak like
you dont speak like
you don't speak like the
you dont speak like the
you don't sound like
you dont sound like
you sound different
you sound strange
you sound so different
you sound very different
you sound too different
not like in the movies
not like the movies
not like in the films
not like the films
not like on tv
not like on the tv
not like in the books
not like the books
not like in school
not like at school
not like i learned
not like i learnt
not like i studied
not like what i learned
not like what i learnt
not like what i studied
not like they taught
not like they taught me
not what i learned
not what i learnt
not what i studied
not what they taught
not what they taught me
different from what i learned
different from what i learnt
different from what i studied
different to what i learned
different to what i learnt
different to what i studied
different from school
different to school
different from the movies
different to the movies
different from the films
different to the films
different from tv
different to tv
different from the tv
different to the tv
different from books
different to books
different from the books
different to the books
different from the course
different to the course
different from my course
different to my course
different from the app
different to the app
different from duolingo
different to duolingo
they didn't teach
they didnt teach
they didn't teach me
they didnt teach me
they didn't teach this
they didnt teach this
they didn't teach that
they didnt teach that
they didn't teach us
they didnt teach us
they did not teach
they did not teach me
they did not teach this
they did not teach that
nobody taught me
nobody taught me that
nobody taught me this
no one taught me
no one taught me that
no one taught me this
i never learned
i never learnt
i never learned that
i never learnt that
i never learned this
i never learnt this
never learned that
never learnt that
never learned this
never learnt this
i didn't learn
i didnt learn
i didn't learn that
i didnt learn that
i didn't learn this
i didnt learn this
didn't learn that
didnt learn that
didn't learn this
didnt learn this
not in my book
not in the book
not in my textbook
not in the textbook
not in my course
not in the course
not in my class
not in the class
not in my lessons
not in the lessons
not in my ielts
not in ielts
not in my oet
not in oet
not in my toefl
not in toefl
not in my exam
not in the exam
not in the test
not in my test
not in my dictionary
not in the dictionary
not in dictionary
not in google
not in google translate
not on google
not on google translate
google translate
google translate doesn't
google translate doesnt
google translate does not
google translate says
google translate said
let me google
let me google that
let me google it
i will google
i'll google
ill google
i'll google that
ill google that
i'll google it
ill google it
i'll translate
ill translate
let me translate
let me translate that
let me translate it
i will translate
i need to translate
need to translate
translate
translate that
translate it
translate please
translate that please
translate it please
translate for me
translate that for me
translate it for me
can you translate
could you translate
can you translate that
could you translate that
can you translate it
could you translate it
please translate
please translate that
please translate it
translation
translation please
what is translation
what is the translation
what's the translation
whats the translation
translation of
translation of that
translation of this
translation of that word
translation of this word
in my language
in my language it is
in my language it's
in my language its
in my language we say
in my language we call
in my language that is
in my language this is
in my country
in my country we say
in my country we call
in my country it is
in my country it's
in my country its
in my country that is
in my country this is
in my country that means
in my country this means
in my country it means
in my country they say
in my country people say
we don't say that
we dont say that
we don't say this
we dont say this
we don't say it like that
we dont say it like that
we don't say it that way
we dont say it that way
we don't have that word
we dont have that word
we don't have this word
we dont have this word
we don't have that
we dont have that
we don't have this
we dont have this
we don't use that word
we dont use that word
we don't use this word
we dont use this word
we don't use that
we dont use that
we don't use this
we dont use this
we say
we say it
we say it different
we say it differently
we say it like
we say that
we say that different
we say that differently
we say this
we say this different
we say this differently
we call it
we call that
we call this
we call it different
we call it differently
we call that different
we call that differently
we call this different
we call this differently
back home we say
back home we call
back home it is
back home it's
back home its
back home that is
back home this is
back home that means
back home this means
back home it means
back home they say
back home people say
at home we say
at home we call
at home it is
at home it's
at home its
at home that means
at home this means
at home it means
where i'm from we say
where im from we say
where i'm from we call
where im from we call
where i'm from it is
where im from it is
where i'm from it's
where im from its
where i'm from that means
where im from that means
where i'm from this means
where im from this means
where i'm from it means
where im from it means
where i'm from they say
where im from they say
where i'm from people say
where im from people say
where i come from we say
where i come from we call
where i come from it is
where i come from it's
where i come from its
where i come from that means
where i come from this means
where i come from it means
where i come from they say
where i come from people say

# ---------- mid-sentence stalls ----------
wait what
wait, what
wait what?
wait, what?
wait wait
wait wait what
wait wait wait
wait wait wait what
wait a second what
wait a sec what
wait a minute what
wait, what did you say
wait what did you say
wait, what was that
wait what was that
wait, what do you mean
wait what do you mean
wait, what does that mean
wait what does that mean
wait, say that again
wait say that again
wait, come again
wait come again
wait, i didn't catch
wait i didnt catch
wait, i didn't get
wait i didnt get
wait, i don't understand
wait i dont understand
wait, i'm lost
wait im lost
wait, i'm confused
wait im confused
hang on what
hang on, what
hang on what?
hang on, what?
hang on what did you say
hang on, what did you say
hang on what was that
hang on, what was that
hang on what do you mean
hang on, what do you mean
hang on say that again
hang on, say that again
hang on come again
hang on, come again
hang on i didn't catch
hang on i didnt catch
hang on i don't understand
hang on i dont understand
hang on i'm lost
hang on im lost
hold on what
hold on, what
hold on what?
hold on, what?
hold on what did you say
hold on, what did you say
hold on what was that
hold on, what was that
hold on what do you mean
hold on, what do you mean
hold on say that again
hold on, say that again
hold on come again
hold on, come again
hold on i didn't catch
hold on i didnt catch
hold on i don't understand
hold on i dont understand
hold on i'm lost
hold on im lost
hold up what
hold up, what
hold up what?
hold up, what?
whoa what
whoa, what
whoa what?
whoa, what?
woah what
woah, what
woah what?
woah, what?
whoa whoa what
woah woah what
whoa wait
woah wait
whoa wait what
woah wait what
whoa hang on
woah hang on
whoa hold on
woah hold on
um what
um, what
um what?
um, what?
uh what
uh, what
uh what?
uh, what?
er what
er, what
er what?
er, what?
erm what
erm, what
erm what?
erm, what?
hmm what
hmm, what
hmm what?
hmm, what?
um sorry
um, sorry
um sorry what
um, sorry, what
um sorry, what
uh sorry
uh, sorry
uh sorry what
uh, sorry, what
uh sorry, what
er sorry
er, sorry
er sorry what
er, sorry, what
erm sorry
erm, sorry
erm sorry what
erm, sorry, what
sorry, um
sorry um
sorry, um, what
sorry um what
sorry, uh
sorry uh
sorry, uh, what
sorry uh what
sorry, er
sorry er
sorry, er, what
sorry er what
sorry, erm
sorry erm
sorry, erm, what
sorry erm what
sorry what
sorry, what
sorry what?
sorry, what?
sorry what now
sorry, what now
sorry what was that
sorry, what was that
sorry what did you say
sorry, what did you say
sorry what do you mean
sorry, what do you mean
sorry what does that mean
sorry, what does that mean
sorry what's that
sorry, what's that
sorry whats that
sorry, whats that
sorry come again
sorry, come again
sorry say again
sorry, say again
sorry say that again
sorry, say that again
sorry say it again
sorry, say it again
sorry once more
sorry, once more
sorry one more time
sorry, one more time
sorry again
sorry, again
sorry could you repeat
sorry, could you repeat
sorry can you repeat
sorry, can you repeat
sorry could you say that again
sorry, could you say that again
sorry can you say that again
sorry, can you say that again
sorry could you slow down
sorry, could you slow down
sorry can you slow down
sorry, can you slow down
sorry could you speak slower
sorry, could you speak slower
sorry can you speak slower
sorry, can you speak slower
sorry i missed that
sorry, i missed that
sorry i didn't catch that
sorry, i didn't catch that
sorry i didnt catch that
sorry, i didnt catch that
sorry i didn't get that
sorry, i didn't get that
sorry i didnt get that
sorry, i didnt get that
sorry i didn't hear that
sorry, i didn't hear that
sorry i didnt hear that
sorry, i didnt hear that
sorry i didn't hear you
sorry, i didn't hear you
sorry i didnt hear you
sorry, i didnt hear you
sorry i can't hear you
sorry, i can't hear you
sorry i cant hear you
sorry, i cant hear you
sorry i couldn't hear you
sorry, i couldn't hear you
sorry i couldnt hear you
sorry, i couldnt hear you
sorry i don't follow
sorry, i don't follow
sorry i dont follow
sorry, i dont follow
sorry i'm not following
sorry, i'm not following
sorry im not following
sorry, im not following
sorry you've lost me
sorry, you've lost me
sorry youve lost me
sorry, youve lost me
sorry you lost me
sorry, you lost me
sorry i'm not with you
sorry, i'm not with you
sorry im not with you
sorry, im not with you
sorry i don't know what you mean
sorry, i don't know what you mean
sorry i dont know what you mean
sorry, i dont know what you mean
sorry i'm not sure what you mean
sorry, i'm not sure what you mean
sorry im not sure what you mean
sorry, im not sure what you mean
sorry i'm not sure i understand
sorry, i'm not sure i understand
sorry im not sure i understand
sorry, im not sure i understand
sorry i'm not sure i follow
sorry, i'm not sure i follow
sorry im not sure i follow
sorry, im not sure i follow
sorry that went over my head
sorry, that went over my head
sorry that made no sense
sorry, that made no sense
sorry that doesn't make sense
sorry, that doesn't make sense
sorry that doesnt make sense
sorry, that doesnt make sense
sorry i'm struggling
sorry, i'm struggling
sorry im struggling
sorry, im struggling
sorry i'm struggling with the accent
sorry, i'm struggling with the accent
sorry im struggling with the accent
sorry, im struggling with the accent
sorry i'm not used to the accent
sorry, i'm not used to the accent
sorry im not used to the accent
sorry, im not used to the accent
sorry your accent
sorry, your accent
sorry the accent
sorry, the accent
sorry i can't understand your accent
sorry, i can't understand your accent
sorry i cant understand your accent
sorry, i cant understand your accent
sorry i don't understand your accent
sorry, i don't understand your accent
sorry i dont understand your accent
sorry, i dont understand your accent
sorry i'm having trouble
sorry, i'm having trouble
sorry im having trouble
sorry, im having trouble
sorry i'm having trouble understanding
sorry, i'm having trouble understanding
sorry im having trouble understanding
sorry, im having trouble understanding
sorry i'm having difficulty
sorry, i'm having difficulty
sorry im having difficulty
sorry, im having difficulty
sorry it's hard to understand
sorry, it's hard to understand
sorry its hard to understand
sorry, its hard to understand
sorry that's hard to understand
sorry, that's hard to understand
sorry thats hard to understand
sorry, thats hard to understand
sorry you're going too fast
sorry, you're going too fast
sorry youre going too fast
sorry, youre going too fast
sorry that was too fast
sorry, that was too fast
sorry too fast
sorry, too fast
sorry you're too fast
sorry, you're too fast
sorry youre too fast
sorry, youre too fast
sorry slow down
sorry, slow down
sorry slower
sorry, slower
sorry slowly
sorry, slowly
sorry can't keep up
sorry, can't keep up
sorry cant keep up
sorry, cant keep up
sorry i can't keep up
sorry, i can't keep up
sorry i cant keep up
sorry, i cant keep up
 */