import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common'; 
import { Observable } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { Developer } from '../developer.model';
import { FirestoreService } from '../services/firestore.service';

@Component({
  selector: 'app-developer-details',
  imports: [RouterLink, CommonModule],
  templateUrl: './developer-details.html',
  styleUrls: ['./developer-details.css']
})
export class DeveloperDetails implements OnInit {

  developer$!: Observable<Developer | undefined>;   
  id: string = '';

  constructor(
    private route: ActivatedRoute,
    private firestoreService: FirestoreService,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id') || '';
    
    this.developer$ = this.firestoreService.getDeveloper(this.id);
  }

  goBack(): void {
    this.router.navigate(['/developers']);
  }
}