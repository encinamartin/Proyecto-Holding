// Importa las utilidades de pruebas de Angular y el componente raíz de la aplicación.
import { TestBed } from '@angular/core/testing';
import { App } from './app';

// Agrupa las pruebas unitarias correspondientes al componente principal App.
describe('App', () => {
  // Configura el módulo de pruebas y compila el componente antes de cada test.
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
  });

  // Verifica que la instancia del componente principal se cree correctamente.
  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  // Verifica el renderizado inicial del título en el DOM del componente.
  it('should render title', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Hello, holding-angular');
  });
});