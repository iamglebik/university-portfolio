import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeveloperDetails } from './developer-details';

describe('DeveloperDetails', () => {
  let component: DeveloperDetails;
  let fixture: ComponentFixture<DeveloperDetails>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DeveloperDetails],
    }).compileComponents();

    fixture = TestBed.createComponent(DeveloperDetails);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
