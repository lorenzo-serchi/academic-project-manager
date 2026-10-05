import { Pipe, PipeTransform } from '@angular/core';
import { formatDistanceToNow } from 'date-fns';

@Pipe({
  name: 'relativeTime',
})
export class RelativeTimePipe implements PipeTransform {
  transform(date?: Date | null): string | undefined | null {
    if (date === undefined) return undefined;
    if (date === null) return null;
    return formatDistanceToNow(date, { addSuffix: true });
  }
}
