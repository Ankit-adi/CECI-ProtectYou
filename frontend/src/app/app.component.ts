import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { ADJUSTERS, SessionService } from './session.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  readonly session = inject(SessionService);
  readonly adjusters = ADJUSTERS;

  onAdjusterChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.session.setAdjuster(value);
    window.location.reload();
  }
}
