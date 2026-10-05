import { Pipe, PipeTransform } from '@angular/core';
import prettyBytes from 'pretty-bytes';

@Pipe({
  name: 'prettyBytes',
})
export class PrettyBytesPipe implements PipeTransform {
  transform(count?: number | null): string | undefined {
    if (count === null || count === undefined) return undefined;
    return prettyBytes(count);
  }
}
