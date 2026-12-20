import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  beforeEach(async () => {
    localStorage.setItem('protectyou.adjusterId', 'adj-uk-1');
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('renders the workbench shell and acting adjuster', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.brand')?.textContent).toContain('ProtectYou Claims');
    const select = compiled.querySelector('select') as HTMLSelectElement;
    expect(select.value).toBe('adj-uk-1');
    expect(select.selectedOptions[0]?.textContent).toContain('Amira Shah');
  });
});
