import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Developer } from '../developer.model';
import { FirestoreService } from '../services/firestore.service';

@Component({
  selector: 'app-developer-form',
  imports: [FormsModule],
  templateUrl: './developer-form.html',
  styleUrls: ['./developer-form.css']
})
export class DeveloperForm implements OnInit {

  developer: Developer = {
    id: '',
    name: '',
    qualification: '',
    salary: 0
  };

  isEditMode = false;
  isLoading = false; 

  constructor(
    private firestoreService: FirestoreService,
    private route: ActivatedRoute,
    private router: Router
  ) { }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEditMode = true;
      this.isLoading = true; 
      
      this.firestoreService.getDeveloper(id).subscribe({
        next: (data) => {
          if (data) {
            this.developer = { ...data };
          }
          setTimeout(() => {
            this.isLoading = false;
          }, 100);
        },
        error: (err) => {
          console.error('Ошибка загрузки:', err);
          this.isLoading = false;
        }
      });
    }
  }

  save(): void {
    if (this.isEditMode) {
      this.firestoreService.updateDeveloper(this.developer.id, this.developer)
        .then(() => this.router.navigate(['/developers']));
    } else {
      this.firestoreService.addDeveloper(this.developer)
        .then(() => this.router.navigate(['/developers']));
    }
  }

  cancel(): void {
    this.router.navigate(['/developers']);
  }
}