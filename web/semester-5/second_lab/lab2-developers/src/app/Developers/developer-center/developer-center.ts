import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-developer-center',
  standalone: true,
  imports: [RouterOutlet],
  templateUrl: './developer-center.html',
  styleUrls: ['./developer-center.css']
})
export class DeveloperCenter {
  constructor() { }
}