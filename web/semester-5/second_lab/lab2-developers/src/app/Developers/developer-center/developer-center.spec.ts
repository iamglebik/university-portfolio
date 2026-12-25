import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeveloperCenter } from './developer-center';

describe('DeveloperCenter', () => {
  let component: DeveloperCenter;
  let fixture: ComponentFixture<DeveloperCenter>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeveloperCenter],
    }).compileComponents();

    fixture = TestBed.createComponent(DeveloperCenter);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
