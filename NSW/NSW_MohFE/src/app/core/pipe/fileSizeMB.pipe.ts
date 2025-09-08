import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'fileSizeMB' })
export class FileSizeMBPipe implements PipeTransform {
  transform(sizeInBytes: number): string {
    const sizeInMB = sizeInBytes / (1024 * 1024);
    return sizeInMB.toFixed(2) + ' MB';
  }
}
