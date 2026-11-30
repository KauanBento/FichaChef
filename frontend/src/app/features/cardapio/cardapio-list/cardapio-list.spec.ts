import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CardapioList } from './cardapio-list';

describe('CardapioList', () => {
  let component: CardapioList;
  let fixture: ComponentFixture<CardapioList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardapioList],
    }).compileComponents();

    fixture = TestBed.createComponent(CardapioList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
