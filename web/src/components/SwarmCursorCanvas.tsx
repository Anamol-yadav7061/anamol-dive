import React, { useEffect, useRef, useState } from 'react';

type ColorTheme = 'violet' | 'pink' | 'mint' | 'peach';

interface Cursor {
  id: string;
  x: number;
  y: number;
  targetX: number;
  targetY: number;
  vx: number;
  vy: number;
  radius: number;
  color: string;
  state: 'idle' | 'moving' | 'clicking' | 'typing' | 'merging';
  squish: number; // 0 to 1
  sparkleOffset: number;
}

const PASTEL_COLORS: Record<ColorTheme, string> = {
  violet: '#8b5cf6',
  pink: '#ec4899',
  mint: '#10b981',
  peach: '#fb923c',
};

export interface SwarmCursorCanvasProps {
  isRunning: boolean;
}

export default function SwarmCursorCanvas({ isRunning }: SwarmCursorCanvasProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const [cursors, setCursors] = useState<Cursor[]>([]);
  const [settings, setSettings] = useState({
    color: 'violet' as ColorTheme,
    size: 12,
    speed: 2,
    sparkle: true,
    reduceMotion: false,
  });
  const [taskMemory, setTaskMemory] = useState<string[]>([]);

  // Targets for demo (simulated phone screen buttons/fields)
  const TARGETS = [
    { x: 300, y: 200, label: 'Settings' },
    { x: 450, y: 200, label: 'Wi-Fi' },
    { x: 600, y: 200, label: 'Bluetooth' },
    { x: 300, y: 320, label: 'Display' },
    { x: 450, y: 320, label: 'Sound' },
    { x: 600, y: 320, label: 'Battery' },
    { x: 300, y: 440, label: 'Apps' },
    { x: 450, y: 440, label: 'Storage' },
    { x: 600, y: 440, label: 'Security' },
  ];

  const getColor = (theme: ColorTheme) => PASTEL_COLORS[theme];

  // Initialize single cursor
  useEffect(() => {
    if (cursors.length === 0) {
      setCursors([
        {
          id: 'cursor-0',
          x: 100,
          y: 300,
          targetX: 100,
          targetY: 300,
          vx: 0,
          vy: 0,
          radius: settings.size,
          color: getColor(settings.color),
          state: 'idle',
          squish: 1,
          sparkleOffset: 0,
        },
      ]);
    }
  }, []);

  // Handle settings changes
  useEffect(() => {
    setCursors((prev) =>
      prev.map((c) => ({ ...c, color: getColor(settings.color), radius: settings.size }))
    );
  }, [settings.color, settings.size]);

  // Animation loop
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    // Resize canvas
    const resize = () => {
      canvas.width = canvas.parentElement!.clientWidth;
      canvas.height = canvas.parentElement!.clientHeight;
    };
    resize();
    window.addEventListener('resize', resize);

    let lastTime = 0;
    let splitTriggered = false;
    let mergeTriggered = false;

    function animate(time: number) {
      const dt = (time - lastTime) / 16;
      lastTime = time;

      // Simulate agent behavior when running
      if (isRunning && !splitTriggered) {
        // Split into multiple cursors (swarm behavior)
        const newCursors: Cursor[] = [];
        TARGETS.forEach((target, i) => {
          newCursors.push({
            id: `swarm-${i}`,
            x: cursors[0]?.x || 100,
            y: cursors[0]?.y || 300,
            targetX: target.x,
            targetY: target.y,
            vx: 0,
            vy: 0,
            radius: settings.size * 0.7,
            color: getColor(settings.color),
            state: 'moving',
            squish: 1,
            sparkleOffset: Math.random() * 100,
          });
        });
        setCursors(newCursors);
        splitTriggered = true;
      }

      if (isRunning && splitTriggered && !mergeTriggered) {
        // Check if all cursors reached targets
        const allArrived = cursors.every(
          (c) => Math.hypot(c.targetX - c.x, c.targetY - c.y) < 5
        );
        if (allArrived) {
          setTimeout(() => {
            // Merge back to one
            setCursors([
              {
                id: 'cursor-0',
                x: TARGETS[TARGETS.length - 1].x,
                y: TARGETS[TARGETS.length - 1].y,
                targetX: TARGETS[TARGETS.length - 1].x,
                targetY: TARGETS[TARGETS.length - 1].y,
                vx: 0,
                vy: 0,
                radius: settings.size,
                color: getColor(settings.color),
                state: 'idle',
                squish: 1,
                sparkleOffset: 0,
              },
            ]);
            mergeTriggered = true;
          }, 600);
        }
      }

      // Update cursor physics
      const nextCursors = cursors.map((c) => {
        let { x, y, vx, vy, squish, state } = c;
        const dx = c.targetX - x;
        const dy = c.targetY - y;
        const dist = Math.hypot(dx, dy);

        // Eased movement
        const ax = (dx / dist) * settings.speed * 0.5 || 0;
        const ay = (dy / dist) * settings.speed * 0.5 || 0;
        vx += ax;
        vy += ay;
        vx *= 0.85;
        vy *= 0.85;
        x += vx;
        y += vy;

        // Squish on arrival
        if (dist < 15 && state === 'moving') {
          state = 'clicking';
          squish = 0.7;
          setTimeout(() => {
            squish = 1;
          }, 200);
        }

        // Sparkle trail offset
        const sparkleOffset = (c.sparkleOffset + dt * 2) % 100;

        return { ...c, x, y, vx, vy, squish, state, sparkleOffset };
      });

      setCursors(nextCursors);

      // Draw
      ctx.clearRect(0, 0, canvas.width, canvas.height);

      // Draw targets (simulated UI elements)
      TARGETS.forEach((t) => {
        ctx.fillStyle = 'rgba(255, 255, 255, 0.06)';
        ctx.beginPath();
        ctx.roundRect(t.x - 50, t.y - 20, 100, 40, 10);
        ctx.fill();
        ctx.strokeStyle = 'rgba(255, 255, 255, 0.15)';
        ctx.stroke();
        ctx.fillStyle = 'rgba(255, 255, 255, 0.7)';
        ctx.font = '12px Inter, sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(t.label, t.x, t.y + 4);
      });

      // Draw each cursor
      nextCursors.forEach((c) => {
        ctx.save();
        ctx.translate(c.x, c.y);

        // Shadow
        ctx.shadowColor = 'rgba(0,0,0,0.15)';
        ctx.shadowBlur = 8;
        ctx.shadowOffsetX = 2;
        ctx.shadowOffsetY = 4;

        // Cursor body (rounded arrow)
        const r = c.radius * c.squish;
        ctx.fillStyle = c.color;
        ctx.beginPath();
        ctx.moveTo(0, -r * 1.2);
        ctx.lineTo(r * 0.8, r * 0.4);
        ctx.lineTo(r * 0.3, r * 0.4);
        ctx.lineTo(r * 0.3, r * 1.2);
        ctx.lineTo(-r * 0.3, r * 1.2);
        ctx.lineTo(-r * 0.3, r * 0.4);
        ctx.lineTo(-r * 0.8, r * 0.4);
        ctx.closePath();
        ctx.fill();

        // Outline
        ctx.strokeStyle = 'rgba(255,255,255,0.6)';
        ctx.lineWidth = 1.5;
        ctx.stroke();

        // Sparkle trail
        if (settings.sparkle && c.state !== 'idle') {
          for (let i = 0; i < 3; i++) {
            const angle = (c.sparkleOffset + i * 40) * (Math.PI / 50);
            const sx = Math.cos(angle) * (r * 1.5);
            const sy = Math.sin(angle) * (r * 1.5);
            ctx.fillStyle = 'rgba(255, 255, 255, 0.6)';
            ctx.beginPath();
            ctx.arc(sx, sy, 1.5, 0, Math.PI * 2);
            ctx.fill();
          }
        }

        // Click ripple
        if (c.state === 'clicking') {
          ctx.strokeStyle = 'rgba(255, 255, 255, 0.4)';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.arc(0, 0, r * 2.5, 0, Math.PI * 2);
          ctx.stroke();
        }

        ctx.restore();
      });

      requestAnimationFrame(animate);
    }

    requestAnimationFrame(animate);
    return () => window.removeEventListener('resize', resize);
  }, [isRunning, settings.size, settings.color, settings.speed, settings.sparkle]);

  return (
    <div className="relative w-full h-[400px] bg-gradient-to-br from-gray-50/50 dark:from-gray-900/50 dark:to-gray-800/50 rounded-xl overflow-hidden border border-white/20 dark:border-gray-700/50">
      <canvas ref={canvasRef} className="w-full h-full block" />
      {/* Overlay hints */}
      {!isRunning && (
        <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
          <div className="bg-black/40 backdrop-blur px-6 py-3 rounded-xl text-white text-sm font-medium">
            Tap START to see swarm cursors in action
          </div>
        </div>
      )}
    </div>
  );
}
