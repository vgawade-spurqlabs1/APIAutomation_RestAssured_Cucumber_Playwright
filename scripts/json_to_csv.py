

os.makedirs(os.path.dirname(args.out), exist_ok=True)
with open(args.out, 'w', newline='', encoding='utf-8') as csvfile:
    writer = csv.writer(csvfile)
    writer.writerow(['name', 'method', 'url', 'query', 'request body', 'response body'])

    if isinstance(results, list):
        for item in results:
            # choose a sensible name for the row: borrowerName if available otherwise id
            name = item.get('borrowerName') or item.get('userName') or item.get('id')
            response_body = json.dumps(item, ensure_ascii=False)
            writer.writerow([name, args.method, args.url, query, request_body, response_body])
    else:
        # no results array - write the whole response as single row
        name = data.get('message', '')
        response_body = json.dumps(data, ensure_ascii=False)
        writer.writerow([name, args.method, args.url, query, request_body, response_body])

print('CSV written to', args.out)
