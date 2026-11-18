import React, { useState } from 'react';
import { ClassScheduleItem } from '@equilearn/contracts';
import { Card } from '../ui/Card';
import { Button } from '../ui/Button';
import { BionicText } from '../ui/BionicText';
import { useAccessibility } from '../../context/AccessibilityContext';
import { Calendar, Clock, MapPin, User, Volume2, Square } from 'lucide-react';

interface ClassScheduleViewProps {
  schedule: ClassScheduleItem[];
}

export const ClassScheduleView: React.FC<ClassScheduleViewProps> = ({ schedule }) => {
  const { speak, stopSpeaking, isSpeaking } = useAccessibility();

  const days: ('All' | 'Monday' | 'Tuesday' | 'Wednesday' | 'Thursday' | 'Friday')[] = [
    'All',
    'Monday',
    'Tuesday',
    'Wednesday',
    'Thursday',
    'Friday',
  ];

  // Default to today's day if weekday, or Monday
  const todayIndex = new Date().getDay(); // 0 is Sunday, 1 is Monday, 5 is Friday
  const defaultDay = todayIndex >= 1 && todayIndex <= 5 ? (days[todayIndex] as typeof days[number]) : 'Monday';

  const [selectedDay, setSelectedDay] = useState<typeof days[number]>(defaultDay);

  const filteredSchedule =
    selectedDay === 'All' ? schedule : schedule.filter((s) => s.dayOfWeek === selectedDay);

  const readScheduleAloud = () => {
    if (filteredSchedule.length === 0) {
      speak(`No scheduled classes found for ${selectedDay}.`);
      return;
    }

    const classesText = filteredSchedule
      .map(
        (c, idx) =>
          `Class ${idx + 1}: ${c.subject} from ${c.startTime} to ${c.endTime} in ${c.room} with ${c.teacherName}.`
      )
      .join(' ');

    const fullAnnouncement = `Schedule for ${selectedDay}. You have ${filteredSchedule.length} classes scheduled. ${classesText}`;
    speak(fullAnnouncement);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Schedule Top Controls */}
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
            <BionicText>Class Routine & Weekly Schedule</BionicText>
          </h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem', margin: '4px 0 0 0' }}>
            <BionicText>Synchronized academic timetable with room locations and speech narration.</BionicText>
          </p>
        </div>

        {/* Read Schedule Aloud Button */}
        <div>
          {!isSpeaking ? (
            <Button
              variant="outline"
              size="sm"
              onClick={readScheduleAloud}
              aria-label={`Read ${selectedDay} schedule aloud (Alt + Windows)`}
              title="Keyboard shortcut: Alt + Windows"
              style={{ minWidth: '220px', justifyContent: 'center' }}
            >
              <Volume2 size={16} aria-hidden="true" />
              <span>Read Schedule ({selectedDay})</span>
            </Button>
          ) : (
            <Button
              variant="secondary"
              size="sm"
              onClick={stopSpeaking}
              style={{ minWidth: '220px', justifyContent: 'center' }}
            >
              <Square size={16} aria-hidden="true" />
              <span>Stop Audio (Alt + Windows)</span>
            </Button>
          )}
        </div>
      </div>

      {/* Day Selector Pill Tabs */}
      <div
        role="tablist"
        aria-label="Filter schedule by day of the week"
        style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}
      >
        {days.map((day) => {
          const isSelected = selectedDay === day;
          return (
            <button
              key={day}
              role="tab"
              aria-selected={isSelected}
              onClick={() => setSelectedDay(day)}
              style={{
                minHeight: '44px',
                padding: '8px 16px',
                borderRadius: '8px',
                border: isSelected ? '2px solid var(--primary-accent)' : '1px solid var(--border-color)',
                backgroundColor: isSelected ? 'var(--primary-light)' : 'var(--bg-surface)',
                color: isSelected ? 'var(--primary-accent)' : 'var(--text-primary)',
                fontWeight: isSelected ? '700' : '500',
                fontSize: '0.88rem',
                cursor: 'pointer',
              }}
              className="focus-ring"
            >
              {day}
            </button>
          );
        })}
      </div>

      {/* Schedule Grid */}
      {filteredSchedule.length === 0 ? (
        <Card>
          <div style={{ textAlign: 'center', padding: '32px 16px', color: 'var(--text-muted)' }}>
            <Calendar size={36} style={{ margin: '0 auto 12px auto', opacity: 0.5 }} />
            <h4 style={{ fontSize: '1.1rem', fontWeight: '600', margin: '0 0 6px 0' }}>No Classes Scheduled</h4>
            <p style={{ margin: 0, fontSize: '0.9rem' }}>You have no academic classes scheduled for this period.</p>
          </div>
        </Card>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '16px' }}>
          {filteredSchedule.map((item) => (
            <Card key={item.id}>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span
                    style={{
                      padding: '3px 10px',
                      borderRadius: '12px',
                      fontSize: '0.75rem',
                      fontWeight: '700',
                      backgroundColor: 'var(--bg-canvas)',
                      border: '1px solid var(--border-color)',
                      color: 'var(--text-muted)',
                      textTransform: 'uppercase',
                    }}
                  >
                    {item.dayOfWeek}
                  </span>

                  <span
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '5px',
                      fontSize: '0.85rem',
                      fontWeight: '700',
                      color: 'var(--primary-accent)',
                    }}
                  >
                    <Clock size={14} aria-hidden="true" />
                    <span>
                      {item.startTime} – {item.endTime}
                    </span>
                  </span>
                </div>

                <h4 style={{ fontSize: '1.15rem', fontWeight: '700', margin: 0, color: 'var(--text-primary)' }}>
                  <BionicText>{item.subject}</BionicText>
                </h4>

                <div
                  style={{
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '6px',
                    fontSize: '0.85rem',
                    color: 'var(--text-muted)',
                    marginTop: '4px',
                    paddingTop: '8px',
                    borderTop: '1px solid var(--border-color)',
                  }}
                >
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                    <MapPin size={14} aria-hidden="true" />
                    <span>Room: <b>{item.room}</b></span>
                  </span>
                  <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                    <User size={14} aria-hidden="true" />
                    <span>Instructor: <b>{item.teacherName}</b></span>
                  </span>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
};
