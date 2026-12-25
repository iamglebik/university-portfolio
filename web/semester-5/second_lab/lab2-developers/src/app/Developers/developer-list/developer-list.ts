import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router, RouterLink, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { filter } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { Developer } from '../developer.model';
import { FirestoreService } from '../services/firestore.service';

@Component({
  selector: 'app-developer-list',
  imports: [RouterLink, CommonModule],
  templateUrl: './developer-list.html',
  styleUrls: ['./developer-list.css']
})
export class DeveloperList implements OnInit {

  developers$!: Observable<Developer[]>;  

  constructor(
    private firestoreService: FirestoreService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadDevelopers();

    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe(() => {
        this.loadDevelopers();
      });
  }

  loadDevelopers(): void {
    this.developers$ = this.firestoreService.getDevelopers();   
  }

  onSelect(developer: Developer): void {
    this.router.navigate(['/developers', developer.id]);
  }

  delete(id: string, event: Event): void {
    event.stopPropagation();
    if (confirm('Удалить разработчика?')) {
      this.firestoreService.deleteDeveloper(id);
    }
  }
}