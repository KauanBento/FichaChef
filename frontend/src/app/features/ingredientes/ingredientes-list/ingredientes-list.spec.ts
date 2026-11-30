import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IngredientesList } from './ingredientes-list';

describe('IngredientesList', () => {
  let component: IngredientesList;
  let fixture: ComponentFixture<IngredientesList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IngredientesList],
    }).compileComponents();

    fixture = TestBed.createComponent(IngredientesList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
