import { IEPDomainId, IEPDomainSummary, IEPQuestionItem } from '@equilearn/contracts';

export const IEP_DOMAIN_LABELS: Record<IEPDomainId, string> = {
  reading_phonological: '1. Reading & Phonological Processing',
  writing_orthographic: '2. Writing & Orthographic Fluency',
  attention_executive: '3. Attention, Focus & Executive Function',
  visual_spatial: '4. Visual & Spatial Perception',
  auditory_verbal: '5. Auditory & Verbal Comprehension',
};

const DOMAIN_PROMPTS: Record<IEPDomainId, string[]> = {
  reading_phonological: [
    'Decodes unfamiliar multi-syllable vocabulary words accurately.',
    'Matches spoken phonemes to written letter combinations without reversals.',
    'Maintains place on a line of text without skipping or repeating lines.',
    'Reads grade-level passages at a comfortable, steady pace.',
    'Recognizes common high-frequency sight words automatically.',
    'Distinguishes similar-looking words (e.g., form/from, quiet/quite).',
    'Uses context clues effectively when encountering new academic terms.',
    'Retains main ideas after reading a multi-paragraph passage silently.',
    'Reads aloud with natural phrasing and attention to punctuation.',
    'Identifies prefixes, suffixes, and root words to infer meaning.',
    'Processes dense textbook paragraphs without excessive visual fatigue.',
    'Separates compound words and syllables accurately during reading.',
    'Follows written multi-step assignment instructions independently.',
    'Self-corrects misread words when meaning breaks down.',
    'Demonstrates confidence when reading in front of peers or teachers.',
  ],
  writing_orthographic: [
    'Organizes thoughts into clear beginning, middle, and ending paragraphs.',
    'Spells high-frequency academic words consistently across drafts.',
    'Maintains consistent letter sizing, spacing, and alignment.',
    'Transfers spoken ideas into written sentences without losing train of thought.',
    'Uses punctuation (periods, commas, question marks) accurately.',
    'Edits and proofreads own written work for missing words.',
    'Copies notes or equations accurately from a board or screen.',
    'Uses assistive speech-to-text or keyboard tools comfortably when writing.',
    'Structures lab reports and summaries using clear headings or bullet points.',
    'Varies sentence structure instead of repeating single short phrases.',
    'Distinguishes homophones (e.g., their/there, your/you’re) in context.',
    'Completes short-answer written responses within standard time frames.',
    'Demonstrates stamina during extended written assignments.',
    'Summarizes key concepts in own words rather than copying verbatim.',
    'Feels comfortable expressing ideas through written or typed work.',
  ],
  attention_executive: [
    'Initiates independent classwork or assignments without prolonged delay.',
    'Sustains focus on a single learning task for 15–25 minutes.',
    'Transitions smoothly between classroom activities or study subjects.',
    'Breaks large multi-day projects into manageable daily steps.',
    'Tracks assignment due dates and class schedules reliably.',
    'Manages digital files, notes, and study flashcards in an organized way.',
    'Monitors own progress and checks work before submitting.',
    'Filters out minor classroom or background auditory distractions.',
    'Remembers multi-step verbal directions without frequent repetition.',
    'Uses focus timers or structured breaks effectively to prevent burnout.',
    'Prioritizes urgent assignments ahead of optional activities.',
    'Recovers focus quickly after a brief interruption or break.',
    'Estimates realistically how much time an assignment will take.',
    'Asks for teacher or peer clarification promptly when stuck.',
    'Regulates frustration when encountering challenging problem sets.',
  ],
  visual_spatial: [
    'Reads high-contrast and tinted/Irlen-styled text comfortably without glare.',
    'Interprets charts, graphs, and labeled biological/math diagrams accurately.',
    'Distinguishes left/right orientation and directional arrows consistently.',
    'Aligns multi-digit numbers and algebraic columns correctly on paper/screen.',
    'Uses spatial mind maps or visual outlines effectively to study.',
    'Locates specific information quickly on a structured dashboard or worksheet.',
    'Maintains visual comfort during 30+ minutes of screen-based reading.',
    'Navigates keyboard focus rings and structured UI layouts without confusion.',
    'Recognizes geometric shapes, symmetry, and transformations accurately.',
    'Benefits from increased line height, letter spacing, or reading rulers.',
    'Reproduces simple diagrams or sketches on a digital whiteboard.',
    'Tracks moving cursor or highlight indicators without eye strain.',
    'Differentiates color-coded categories and priority badges clearly.',
    'Reads mathematical symbols (+, -, ×, ÷, =) accurately without transposition.',
    'Prefers clean, uncluttered single-column layouts over dense multi-column pages.',
  ],
  auditory_verbal: [
    'Understands spoken teacher explanations at normal conversational speed.',
    'Retains key facts from audio narration or text-to-speech playback.',
    'Explains academic concepts clearly using spoken language.',
    'Participates actively in small-group or study-buddy discussions.',
    'Follows spoken sequences (first, next, finally) accurately.',
    'Identifies main ideas when listening to recorded lessons or podcasts.',
    'Articulates questions clearly when seeking help from educators.',
    'Benefits from adjustable TTS speech rates (0.75x–1.5x) during study.',
    'Distinguishes similar-sounding words in noisy environments.',
    'Uses verbal rehearsal or self-talk to memorize flashcard definitions.',
    'Responds thoughtfully to Socratic guiding questions during tutoring.',
    'Summarizes peer explanations accurately in own words.',
    'Demonstrates strong oral vocabulary compared to written output.',
    'Uses voice-note or audio-transcript submissions effectively.',
    'Listens attentively to classmates during collaborative sessions.',
  ],
};

export const IEP_75_QUESTIONS: IEPQuestionItem[] = (Object.keys(DOMAIN_PROMPTS) as IEPDomainId[]).flatMap(
  (domain, dIdx) =>
    DOMAIN_PROMPTS[domain].map((prompt, qIdx) => ({
      id: `iep-q-${dIdx + 1}-${qIdx + 1}`,
      domain,
      prompt,
    }))
);

export function computeIEPSynthesis(scores: Record<string, number>): {
  domainSummaries: IEPDomainSummary[];
  overallAverage: number;
  recommendedAccommodations: string[];
} {
  const domainIds = Object.keys(IEP_DOMAIN_LABELS) as IEPDomainId[];
  const domainSummaries: IEPDomainSummary[] = domainIds.map((domain) => {
    const items = IEP_75_QUESTIONS.filter((q) => q.domain === domain);
    const total = items.reduce((acc, q) => acc + (scores[q.id] ?? 3), 0);
    const avg = Number((total / items.length).toFixed(2));
    return {
      domain,
      label: IEP_DOMAIN_LABELS[domain],
      averageScore: avg,
      itemCount: items.length,
    };
  });

  const overallAverage = Number(
    (domainSummaries.reduce((acc, d) => acc + d.averageScore, 0) / domainSummaries.length).toFixed(2)
  );

  const recommendedAccommodations: string[] = [];
  for (const summary of domainSummaries) {
    if (summary.domain === 'reading_phonological' && summary.averageScore < 3.4) {
      recommendedAccommodations.push(
        'Enable Lexend/OpenDyslexic typography, Bionic Reading saccades, and on-demand TTS narration for reading passages.'
      );
    }
    if (summary.domain === 'writing_orthographic' && summary.averageScore < 3.4) {
      recommendedAccommodations.push(
        'Allow multi-modal submissions (voice-note transcripts and typed responses) and provide structured sentence starters.'
      );
    }
    if (summary.domain === 'attention_executive' && summary.averageScore < 3.4) {
      recommendedAccommodations.push(
        'Activate Dyslexia Task Simplification (DTS) step-by-step checklists and 15–25 min Focus Mode timer intervals.'
      );
    }
    if (summary.domain === 'visual_spatial' && summary.averageScore < 3.4) {
      recommendedAccommodations.push(
        'Apply Irlen tinted background themes (Cream/Peach/Mint), Reading Ruler, and increased line spacing (1.8+).'
      );
    }
    if (summary.domain === 'auditory_verbal' && summary.averageScore < 3.4) {
      recommendedAccommodations.push(
        'Provide written visual summaries alongside verbal instructions and allow 0.85x TTS playback speed.'
      );
    }
  }

  if (recommendedAccommodations.length === 0) {
    recommendedAccommodations.push(
      'Student demonstrates strong independent fluency across all 5 domains. Maintain standard UDL access to Focus Mode and Flashcards.'
    );
  }

  return { domainSummaries, overallAverage, recommendedAccommodations };
}
