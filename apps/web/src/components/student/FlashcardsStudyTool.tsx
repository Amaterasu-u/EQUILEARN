import React, { useState, useEffect, useCallback } from 'react';
import { FlashcardDeck } from '@equilearn/contracts';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import {
  Volume2,
  RotateCw,
  ChevronLeft,
  ChevronRight,
  HelpCircle,
  CheckCircle2,
  BookOpen,
  Plus,
  X,
  Sparkles,
} from 'lucide-react';

interface FlashcardsStudyToolProps {
  decks: FlashcardDeck[];
  onToggleMastery: (deckId: string, cardId: string) => Promise<void>;
  onAddCard?: (deckId: string, card: { front: string; back: string; hint?: string; subject: string }) => Promise<void>;
}

export const FlashcardsStudyTool: React.FC<FlashcardsStudyToolProps> = ({ decks, onToggleMastery, onAddCard }) => {
  const { speak } = useAccessibility();

  const [selectedDeckId, setSelectedDeckId] = useState(decks[0]?.id || '');
  const [currentCardIndex, setCurrentCardIndex] = useState(0);
  const [isFlipped, setIsFlipped] = useState(false);
  const [showHint, setShowHint] = useState(false);

  // Custom term creation form state
  const [isCreatingCard, setIsCreatingCard] = useState(false);
  const [newFront, setNewFront] = useState('');
  const [newBack, setNewBack] = useState('');
  const [newHint, setNewHint] = useState('');

  const activeDeck = decks.find((d) => d.id === selectedDeckId) || decks[0];
  const cards = activeDeck?.cards || [];
  const currentCard = cards[currentCardIndex] || cards[0];

  // Reset card state when deck changes
  const handleSelectDeck = (deckId: string) => {
    setSelectedDeckId(deckId);
    setCurrentCardIndex(0);
    setIsFlipped(false);
    setShowHint(false);
  };

  const handleNext = useCallback(() => {
    if (cards.length === 0) return;
    setCurrentCardIndex((prev) => (prev + 1) % cards.length);
    setIsFlipped(false);
    setShowHint(false);
  }, [cards.length]);

  const handleCreateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newFront.trim() || !newBack.trim() || !onAddCard) return;

    await onAddCard(activeDeck.id, {
      front: newFront.trim(),
      back: newBack.trim(),
      hint: newHint.trim() || undefined,
      subject: activeDeck.subject,
    });

    setNewFront('');
    setNewBack('');
    setNewHint('');
    setIsCreatingCard(false);
    speak(`New study flashcard added to ${activeDeck.subject}!`);
  };

  const handlePrev = useCallback(() => {
    if (cards.length === 0) return;
    setCurrentCardIndex((prev) => (prev - 1 + cards.length) % cards.length);
    setIsFlipped(false);
    setShowHint(false);
  }, [cards.length]);

  const handleFlip = useCallback(() => {
    setIsFlipped((prev) => !prev);
  }, []);

  // Keyboard navigation for study session: Space = Flip, ArrowLeft = Prev, ArrowRight = Next
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // Don't intercept if user is typing in an input
      if (['INPUT', 'TEXTAREA'].includes((e.target as HTMLElement)?.tagName)) return;

      if (e.code === 'Space') {
        e.preventDefault();
        handleFlip();
      } else if (e.code === 'ArrowRight') {
        e.preventDefault();
        handleNext();
      } else if (e.code === 'ArrowLeft') {
        e.preventDefault();
        handlePrev();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [handleFlip, handleNext, handlePrev]);

  // Voice Command Listener for Flashcards
  useEffect(() => {
    const handleVoiceCmd = (e: any) => {
      const detail = e.detail || {};
      const { action } = detail;
      if (action === 'card_flip') {
        handleFlip();
      } else if (action === 'card_next') {
        handleNext();
      } else if (action === 'card_prev') {
        handlePrev();
      } else if (action === 'card_hint') {
        setShowHint(true);
      } else if (action === 'card_master' && activeDeck && currentCard) {
        onToggleMastery(activeDeck.id, currentCard.id);
      }
    };

    window.addEventListener('equilearn:flashcard-command', handleVoiceCmd);
    return () => window.removeEventListener('equilearn:flashcard-command', handleVoiceCmd);
  }, [handleFlip, handleNext, handlePrev, activeDeck, currentCard, onToggleMastery]);

  if (!currentCard) return null;

  const masteredCount = cards.filter((c) => c.mastered).length;
  const progressPercent = Math.round((masteredCount / Math.max(1, cards.length)) * 100);

  const readCardAloud = () => {
    const side = isFlipped ? 'Definition' : 'Vocabulary Term';
    const text = isFlipped ? currentCard.back : currentCard.front;
    speak(`${side}: ${text}. ${showHint && currentCard.hint ? `Hint: ${currentCard.hint}` : ''}`);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Top Controls & Deck Switcher */}
      <div
        style={{
          display: 'flex',
          flexWrap: 'wrap',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '12px',
          padding: '16px 20px',
          backgroundColor: 'var(--bg-surface)',
          border: '1px solid var(--border-color)',
          borderRadius: '10px',
        }}
      >
        <div>
          <h3 style={{ fontSize: '1.25rem', fontWeight: '700', margin: 0 }}>
            <BionicText>Spaced-Repetition Study Flashcards</BionicText>
          </h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: '4px 0 0 0' }}>
            <BionicText>Neurodivergent study rhythm with pronunciation assistance and hint anchors.</BionicText>
          </p>
        </div>

        {/* Deck Picker */}
        <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
          {decks.map((deck) => (
            <button
              key={deck.id}
              onClick={() => handleSelectDeck(deck.id)}
              style={{
                minHeight: '44px',
                padding: '8px 14px',
                borderRadius: '8px',
                border: deck.id === selectedDeckId ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: deck.id === selectedDeckId ? 'var(--primary-light)' : 'var(--bg-canvas)',
                color: deck.id === selectedDeckId ? 'var(--primary-accent)' : 'var(--text-primary)',
                fontWeight: deck.id === selectedDeckId ? '700' : '500',
                fontSize: '0.88rem',
                cursor: 'pointer',
              }}
              className="focus-ring"
            >
              <BookOpen size={15} style={{ display: 'inline', marginRight: '6px' }} />
              <span>{deck.subject}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Progress Bar & Deck Source Info */}
      <div
        style={{
          padding: '14px 18px',
          backgroundColor: 'var(--bg-surface)',
          borderRadius: '8px',
          border: '1px solid var(--border-color)',
          display: 'flex',
          flexDirection: 'column',
          gap: '10px',
        }}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span
              style={{
                fontSize: '0.78rem',
                fontWeight: '700',
                padding: '3px 8px',
                borderRadius: '6px',
                backgroundColor: 'var(--primary-light)',
                color: 'var(--primary-accent)',
                textTransform: 'uppercase',
              }}
            >
              Curriculum Deck (Set by Teacher Dr. Sarah Johnson)
            </span>
            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              {activeDeck.title}
            </span>
          </div>

          {onAddCard && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => setIsCreatingCard((prev) => !prev)}
              aria-label="Add custom flashcard"
            >
              {isCreatingCard ? <X size={15} /> : <Plus size={15} />}
              <span>{isCreatingCard ? 'Cancel' : 'Add Custom Term'}</span>
            </Button>
          )}
        </div>

        {/* Expandable Custom Term Form */}
        {isCreatingCard && (
          <form
            onSubmit={handleCreateSubmit}
            style={{
              padding: '16px',
              backgroundColor: 'var(--bg-canvas)',
              borderRadius: '8px',
              border: '1px solid var(--border-color)',
              display: 'flex',
              flexDirection: 'column',
              gap: '12px',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '6px', fontSize: '0.9rem', fontWeight: '700' }}>
              <Sparkles size={16} color="var(--primary-accent)" />
              <span>Create New Flashcard for {activeDeck.subject}:</span>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '10px' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: '600', marginBottom: '4px' }}>
                  Front (Term / Concept):
                </label>
                <input
                  type="text"
                  required
                  placeholder="e.g., Golgi Apparatus"
                  value={newFront}
                  onChange={(e) => setNewFront(e.target.value)}
                  style={{
                    width: '100%',
                    padding: '8px 10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                    boxSizing: 'border-box',
                  }}
                  className="focus-ring"
                />
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: '600', marginBottom: '4px' }}>
                  Back (Definition / Meaning):
                </label>
                <input
                  type="text"
                  required
                  placeholder="e.g., Packages and ships cellular proteins"
                  value={newBack}
                  onChange={(e) => setNewBack(e.target.value)}
                  style={{
                    width: '100%',
                    padding: '8px 10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                    boxSizing: 'border-box',
                  }}
                  className="focus-ring"
                />
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.82rem', fontWeight: '600', marginBottom: '4px' }}>
                  Optional Memory Hint:
                </label>
                <input
                  type="text"
                  placeholder="e.g., Cellular post office"
                  value={newHint}
                  onChange={(e) => setNewHint(e.target.value)}
                  style={{
                    width: '100%',
                    padding: '8px 10px',
                    borderRadius: '6px',
                    border: '1px solid var(--border-color)',
                    backgroundColor: 'var(--bg-surface)',
                    color: 'var(--text-primary)',
                    boxSizing: 'border-box',
                  }}
                  className="focus-ring"
                />
              </div>
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '8px' }}>
              <Button type="button" variant="ghost" size="sm" onClick={() => setIsCreatingCard(false)}>
                Cancel
              </Button>
              <Button type="submit" variant="primary" size="sm">
                Save Flashcard
              </Button>
            </div>
          </form>
        )}

        <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', marginTop: '4px' }}>
          <span style={{ fontWeight: '600' }}>
            Progress: {masteredCount} of {cards.length} Terms Mastered
          </span>
          <span style={{ fontWeight: '700', color: 'var(--primary-accent)' }}>{progressPercent}%</span>
        </div>
        <div style={{ height: '8px', backgroundColor: 'var(--border-color)', borderRadius: '4px', overflow: 'hidden' }}>
          <div
            style={{
              height: '100%',
              width: `${progressPercent}%`,
              backgroundColor: '#10b981',
              borderRadius: '4px',
              transition: 'width 0.3s ease',
            }}
          />
        </div>
      </div>

      {/* Central Interactive Flashcard */}
      <div
        tabIndex={0}
        role="region"
        aria-label={`Flashcard: ${isFlipped ? 'Definition' : 'Term'} for ${currentCard.front}. Press Space to flip.`}
        style={{
          minHeight: '280px',
          borderRadius: '16px',
          border: '2px solid var(--border-color)',
          backgroundColor: isFlipped ? 'var(--bg-surface)' : 'var(--primary-light)',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          padding: '28px',
          boxShadow: '0 8px 16px rgba(0, 0, 0, 0.05)',
          cursor: 'pointer',
          transition: 'all 0.2s ease',
        }}
        onClick={handleFlip}
        className="focus-ring"
      >
        {/* Card Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span
            style={{
              fontSize: '0.8rem',
              fontWeight: '700',
              textTransform: 'uppercase',
              letterSpacing: '0.05em',
              color: isFlipped ? 'var(--text-muted)' : 'var(--primary-accent)',
            }}
          >
            {isFlipped ? 'Definition / Explanation' : 'Concept / Term'} ({currentCardIndex + 1}/{cards.length})
          </span>

          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            {currentCard.mastered && (
              <span
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '4px',
                  fontSize: '0.8rem',
                  fontWeight: '700',
                  color: '#059669',
                  backgroundColor: '#d1fae5',
                  padding: '3px 8px',
                  borderRadius: '12px',
                }}
              >
                <CheckCircle2 size={13} /> Mastered
              </span>
            )}

            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                readCardAloud();
              }}
              aria-label="Read card text aloud (Alt + Windows)"
              title="Hear card aloud (Alt + Windows)"
              style={{
                width: '44px',
                height: '44px',
                minWidth: '44px',
                minHeight: '44px',
                borderRadius: '6px',
                border: '1px solid var(--border-color)',
                backgroundColor: 'var(--bg-surface)',
                color: 'var(--primary-accent)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                cursor: 'pointer',
              }}
              className="focus-ring"
            >
              <Volume2 size={18} aria-hidden="true" />
            </button>
          </div>
        </div>

        {/* Card Center Content */}
        <div style={{ textAlign: 'center', padding: '24px 12px' }}>
          <h4
            style={{
              fontSize: isFlipped ? '1.35rem' : '1.75rem',
              fontWeight: '700',
              lineHeight: 1.4,
              margin: 0,
              color: 'var(--text-primary)',
            }}
          >
            <BionicText>{isFlipped ? currentCard.back : currentCard.front}</BionicText>
          </h4>

          {/* Optional Hint */}
          {currentCard.hint && (
            <div style={{ marginTop: '16px' }}>
              {!showHint ? (
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    setShowHint(true);
                  }}
                  style={{
                    background: 'none',
                    border: 'none',
                    color: 'var(--primary-accent)',
                    fontSize: '0.85rem',
                    fontWeight: '600',
                    cursor: 'pointer',
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '4px',
                  }}
                >
                  <HelpCircle size={14} /> Need a hint?
                </button>
              ) : (
                <span style={{ fontSize: '0.88rem', color: 'var(--text-muted)', fontStyle: 'italic' }}>
                  Hint: {currentCard.hint}
                </span>
              )}
            </div>
          )}
        </div>

        {/* Card Bottom Indicator */}
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '6px', fontSize: '0.82rem', color: 'var(--text-muted)' }}>
          <RotateCw size={14} />
          <span>Click card or press <b>Spacebar</b> to flip</span>
        </div>
      </div>

      {/* Navigation & Mastery Controls */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button
            variant="outline"
            size="sm"
            onClick={handlePrev}
            aria-label="Previous card (Left Arrow)"
            title="Left Arrow key"
          >
            <ChevronLeft size={16} />
            <span>Previous</span>
          </Button>
          <Button
            variant="outline"
            size="sm"
            onClick={handleNext}
            aria-label="Next card (Right Arrow)"
            title="Right Arrow key"
          >
            <span>Next</span>
            <ChevronRight size={16} />
          </Button>
        </div>

        {/* Mastery Toggle Button */}
        <div>
          <button
            type="button"
            onClick={() => onToggleMastery(activeDeck.id, currentCard.id)}
            style={{
              minHeight: '44px',
              padding: '8px 16px',
              borderRadius: '8px',
              border: currentCard.mastered ? '2px solid #10b981' : '1px solid var(--border-color)',
              backgroundColor: currentCard.mastered ? '#d1fae5' : 'var(--bg-surface)',
              color: currentCard.mastered ? '#047857' : 'var(--text-primary)',
              fontWeight: '700',
              fontSize: '0.88rem',
              cursor: 'pointer',
              display: 'inline-flex',
              alignItems: 'center',
              gap: '8px',
            }}
            className="focus-ring"
          >
            <CheckCircle2 size={16} color={currentCard.mastered ? '#059669' : 'currentColor'} aria-hidden="true" />
            <span>{currentCard.mastered ? 'Mastered! Click to Review Again' : 'Mark as Mastered'}</span>
          </button>
        </div>
      </div>
    </div>
  );
};
