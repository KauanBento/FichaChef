import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PageFooter } from '../page-footer/page-footer';
import { Sidebar } from '../sidebar/sidebar';
import { ToastContainer } from '../toast-container/toast-container';

@Component({
  imports: [RouterOutlet, Sidebar, PageFooter, ToastContainer],
  selector: 'app-main-layout',
  styleUrl: './main-layout.css',
  templateUrl: './main-layout.html',
})
export class MainLayout {}
