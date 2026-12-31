import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'vp-landing',
  standalone: true,
  template: `
    <main class="landing">
      <header class="brand" aria-label="VERIPATH">
        <span class="brand-mark" aria-hidden="true">V</span>
        <span>VERIPATH</span>
      </header>

      <section class="hero" aria-labelledby="hero-title">
        <p class="eyebrow">TRUST EVERY OPPORTUNITY</p>
        <h1 id="hero-title">Make your next opportunity a <span>safer one.</span></h1>
        <p class="intro">
          VERIPATH is being prepared to help assess job offers and scholarship
          announcements using explainable risk indicators.
        </p>
        <div class="notice" role="status">
          <span class="notice-dot" aria-hidden="true"></span>
          Project setup is ready. Detection features are coming in the next phases.
        </div>
        <p class="disclaimer">
          Automated assessments are indicators, not guarantees or proof of fraud.
        </p>
      </section>

      <footer>© VERIPATH · Intelligent opportunity assessment</footer>
    </main>
  `,
  styleUrl: './landing.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LandingComponent {}
