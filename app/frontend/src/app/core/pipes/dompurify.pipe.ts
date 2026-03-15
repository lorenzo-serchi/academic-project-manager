import { Pipe, PipeTransform } from '@angular/core';
import DOMPurify from 'dompurify';

@Pipe({
  name: 'dompurify',
})
export class DompurifyPipe implements PipeTransform {
  transform(html: string | undefined): string | undefined {
    if (html === undefined) return undefined;
    return DOMPurify.sanitize(html);
  }
}
