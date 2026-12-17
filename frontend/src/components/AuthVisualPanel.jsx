import Brand from './Brand.jsx';

export default function AuthVisualPanel({ register, theme }) {
    const isLight = theme === 'light';
    const artSrc = `${import.meta.env.BASE_URL}media/${
        isLight ? 'auth-art-light.jpg' : 'auth-art-dark.jpg'
    }`;

    return (
        <aside
            className={`relative hidden min-w-0 flex-col justify-between overflow-hidden rounded-2xl border p-8 lg:flex xl:p-11 ${
                isLight
                    ? 'border-rule bg-[#eaece9] text-[#12211c]'
                    : 'border-white/10 bg-[#0c1118] text-[#f3f6fa]'
            }`}
        >
            <img
                src={artSrc}
                alt=""
                aria-hidden="true"
                className={`pointer-events-none absolute inset-0 h-full w-full object-cover select-none ${
                    isLight ? 'object-[68%_center]' : 'object-center'
                }`}
            />

            {/* Subtle corner scrims preserve full artwork brilliance while guaranteeing text legibility */}
            <div
                aria-hidden="true"
                className={`pointer-events-none absolute inset-0 ${
                    isLight
                        ? 'bg-gradient-to-tr from-[#f1f4f1] via-[#f1f4f1]/55 to-transparent'
                        : 'bg-gradient-to-tr from-[#090d13]/95 via-[#090d13]/35 to-transparent'
                }`}
            />
            <div
                aria-hidden="true"
                className={`pointer-events-none absolute inset-x-0 bottom-0 h-56 ${
                    isLight
                        ? 'bg-gradient-to-t from-[#f0f3f0]/95 via-[#f0f3f0]/45 to-transparent'
                        : 'bg-gradient-to-t from-[#090d13]/85 via-[#090d13]/25 to-transparent'
                }`}
            />
            <div
                aria-hidden="true"
                className={`pointer-events-none absolute inset-x-0 top-0 h-32 ${
                    isLight
                        ? 'bg-gradient-to-b from-[#eff2ef]/85 to-transparent'
                        : 'bg-gradient-to-b from-[#090d13]/80 to-transparent'
                }`}
            />

            <div className="relative z-10">
                <Brand />
            </div>

            <div className="relative z-10 mt-auto max-w-[31ch]">
                <p
                    className={`text-[clamp(2rem,3vw,3rem)] font-semibold leading-[1.06] tracking-tight ${
                        isLight ? 'text-[#10201a]' : 'text-[#f8fafc]'
                    }`}
                >
                    {register ? 'Open a paper account.' : 'Paper trading workspace.'}
                </p>
                <p
                    className={`mt-3 text-sm leading-relaxed sm:text-[15px] ${
                        isLight ? 'text-[#31473e]' : 'text-[#c2cdd9]'
                    }`}
                >
                    {register
                        ? 'Practice simulated market analysis and orders with virtual INR capital.'
                        : 'Return to your simulated markets, portfolio tracking, and strategy lab.'}
                </p>

                <p
                    className={`mt-7 inline-flex items-center gap-2 font-mono text-[10px] font-medium uppercase tracking-[0.18em] ${
                        isLight ? 'text-[#09694d]' : 'text-[#36d399]'
                    }`}
                >
                    <span className="h-1.5 w-1.5 rounded-full bg-current" aria-hidden="true" />
                    Educational paper-trading simulation
                </p>
            </div>
        </aside>
    );
}
