import React, { useEffect, useRef } from 'react';

const BackgroundAnimation = () => {
    const canvasRef = useRef(null);

    useEffect(() => {
        const canvas = canvasRef.current;
        const ctx = canvas.getContext('2d');
        let animationFrameId;
        let dots = [];

        // Resize canvas to fill window
        const resizeCanvas = () => {
            canvas.width = window.innerWidth;
            canvas.height = window.innerHeight;
            initDots();
        };

        class Dot {
            constructor() {
                this.reset();
                // Randomize initial Y to distribute dots across the screen on load
                this.y = Math.random() * canvas.height;
            }

            reset() {
                // X position: random across width
                this.x = Math.random() * canvas.width;
                // Y position: start slightly below the bottom edge
                this.y = canvas.height + Math.random() * 100;
                // Z depth: 0.1 (far) to 1 (close)
                this.z = Math.random() * 0.9 + 0.1; 
                
                // Soft blue tones as requested
                const colors = ['#2563eb', '#3b82f6', '#60a5fa'];
                this.color = colors[Math.floor(Math.random() * colors.length)];
                
                // Horizontal drift (diagonally upward)
                this.vx = (Math.random() - 0.5) * 0.8 * this.z;
                
                // Glow and flicker properties
                this.baseOpacity = Math.random() * 0.5 + 0.3; // 0.3 to 0.8
                this.opacity = this.baseOpacity;
                this.flickerSpeed = Math.random() * 0.03 + 0.01;
                this.flickerAngle = Math.random() * Math.PI * 2;
            }

            update() {
                // Calculate scale based on Y position for depth illusion
                let normalizedY = this.y / canvas.height; 
                if (normalizedY < 0) normalizedY = 0;
                
                // Speed depends on Z depth and Y scale (slower as it goes further up/away)
                const speed = (0.3 + this.z * 1.5) * (0.5 + normalizedY * 0.8);
                this.y -= speed;
                this.x += this.vx;

                // Update flicker
                this.flickerAngle += this.flickerSpeed;
                this.opacity = this.baseOpacity + Math.sin(this.flickerAngle) * 0.2;

                // Reset if off screen (top or sides)
                if (this.y < -20 || this.x < -20 || this.x > canvas.width + 20) {
                    this.reset();
                }
            }

            draw() {
                // Size depends on depth (z) and position (y) simulating a tunnel/perspective
                let normalizedY = this.y / canvas.height;
                const size = Math.max(0.5, (this.z * 3 + 1) * Math.pow(normalizedY, 0.8));

                ctx.save();
                ctx.globalAlpha = Math.max(0, Math.min(1, this.opacity));
                
                // Dynamic blur/glow based on depth and size
                ctx.shadowBlur = size * 3;
                ctx.shadowColor = this.color;

                // If dot is very far away, lower its opacity slightly
                if (this.z < 0.4) {
                    ctx.globalAlpha *= 0.6;
                }

                ctx.beginPath();
                ctx.arc(this.x, this.y, size, 0, Math.PI * 2);
                ctx.fillStyle = this.color;
                ctx.fill();
                ctx.restore();
            }
        }

        const initDots = () => {
            dots = [];
            // Maintain lots of empty space. Density = 1 dot per 12000 pixels.
            const numDots = Math.floor((canvas.width * canvas.height) / 12000); 
            const finalNumDots = Math.min(Math.max(numDots, 50), 250);
            
            for (let i = 0; i < finalNumDots; i++) {
                dots.push(new Dot());
            }
        };

        const animate = () => {
            // Clear canvas entirely (relying on App.css for background color)
            ctx.clearRect(0, 0, canvas.width, canvas.height);

            dots.forEach(dot => {
                dot.update();
                dot.draw();
            });

            animationFrameId = requestAnimationFrame(animate);
        };

        window.addEventListener('resize', resizeCanvas);
        resizeCanvas();
        animate();

        return () => {
            window.removeEventListener('resize', resizeCanvas);
            cancelAnimationFrame(animationFrameId);
        };
    }, []);

    return (
        <canvas
            ref={canvasRef}
            style={{
                position: 'fixed',
                top: 0,
                left: 0,
                width: '100vw',
                height: '100vh',
                zIndex: -1,
                pointerEvents: 'none',
                background: '#f8fafc' // clean light-gray/white canvas
            }}
        />
    );
};

export default BackgroundAnimation;
